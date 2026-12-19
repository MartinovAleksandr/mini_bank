package bank.application;

import bank.adapters.InMemoryRepository;
import bank.adapters.RepositoryAccountAdapter;
import bank.domain.AccountNumber;
import bank.domain.BankAccount;
import bank.domain.BankInvariant;
import bank.domain.DebitAccount;
import bank.domain.NoCommission;
import bank.ports.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class TransferLoadSimulator {
    private final int accountCount;
    private final double initialBalance;
    private final int requestCount;
    private final long seed;
    private final long ioDelayMillis;

    public TransferLoadSimulator(int accountCount, double initialBalance, int requestCount, long seed, long ioDelayMillis) {
        if (accountCount < 2) {
            throw new IllegalArgumentException("At least two accounts are required");
        }
        if (requestCount < 0) {
            throw new IllegalArgumentException("Request count must not be negative");
        }
        this.accountCount = accountCount;
        this.initialBalance = initialBalance;
        this.requestCount = requestCount;
        this.seed = seed;
        this.ioDelayMillis = ioDelayMillis;
    }

    public LoadRunResult run(ExecutionMode mode) throws InterruptedException {
        InMemoryRepository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        List<AccountNumber> numbers = new ArrayList<>();
        for (int i = 1; i <= accountCount; i++) {
            AccountNumber number = accountNumber(i);
            numbers.add(number);
            repository.save(new DebitAccount(number, "Owner" + i, initialBalance));
        }
        double initialTotal = BankInvariant.totalBalance(repository.findAll());

        ExecutorService executor = createExecutor(mode);
        ScheduledExecutorService monitorExecutor = Executors.newSingleThreadScheduledExecutor(named("monitor-"));
        TransferProcessingStats stats = new TransferProcessingStats();
        ScheduledFuture<?> monitorTask = null;
        try {
            TransferDispatcher dispatcher = new TransferDispatcher(executor,
                    new TransferApplicationService(new RepositoryAccountAdapter(repository),
                            new TransferService(new NoCommission(), message -> {})), ioDelayMillis, stats);
            monitorTask = monitorExecutor.scheduleAtFixedRate(
                    new ScheduledBankMonitor(repository.findAll(), initialTotal, stats),
                    0, 1, TimeUnit.SECONDS);

            List<TransferRequest> requests = TransferRequestFactory.mixedBatch(numbers, requestCount, seed);
            List<Future<TransferResult>> futures = new ArrayList<>(requestCount);
            long started = System.nanoTime();
            for (TransferRequest request : requests) {
                futures.add(dispatcher.submit(request));
            }
            executor.shutdown();
            boolean terminated = executor.awaitTermination(120, TimeUnit.SECONDS);
            if (!terminated) {
                executor.shutdownNow();
                throw new IllegalStateException("Executor did not terminate for mode " + mode);
            }
            long durationMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
            List<TransferResult> results = TransferResultCollector.collect(requests, futures, 10);
            double finalTotal = BankInvariant.totalBalance(repository.findAll());
            List<String> sampleThreads = dispatcher.workerThreadNames().stream().limit(10).toList();
            return new LoadRunResult(
                    mode,
                    requestCount,
                    dispatcher.received(),
                    dispatcher.submitted(),
                    dispatcher.workerThreadNames().size(),
                    durationMillis,
                    TransferResultCollector.countByCategory(results),
                    sampleThreads,
                    initialTotal,
                    finalTotal,
                    BankInvariant.isPreserved(initialTotal, repository.findAll()));
        } finally {
            if (monitorTask != null) {
                monitorTask.cancel(false);
            }
            monitorExecutor.shutdown();
            monitorExecutor.awaitTermination(5, TimeUnit.SECONDS);
            executor.shutdownNow();
        }
    }

    public static ExecutorService createExecutor(ExecutionMode mode) {
        return switch (mode) {
            case SINGLE -> Executors.newSingleThreadExecutor(named("single-worker-"));
            case FIXED -> Executors.newFixedThreadPool(4, named("fixed-worker-"));
            case CACHED -> Executors.newCachedThreadPool(named("cached-worker-"));
        };
    }

    private static ThreadFactory named(String prefix) {
        AtomicInteger counter = new AtomicInteger(1);
        return runnable -> {
            Thread thread = new Thread(runnable, prefix + counter.getAndIncrement());
            thread.setDaemon(false);
            return thread;
        };
    }

    private static AccountNumber accountNumber(int index) {
        return new AccountNumber(String.format("%010d", index));
    }
}
