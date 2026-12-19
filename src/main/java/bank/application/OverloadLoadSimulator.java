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
import java.util.concurrent.*;

public class OverloadLoadSimulator {
    private final int accountCount;
    private final double initialBalance;
    private final int requestCount;
    private final long seed;
    private final long ioDelayMillis;

    public OverloadLoadSimulator(int accountCount, double initialBalance, int requestCount, long seed, long ioDelayMillis) {
        this.accountCount = accountCount;
        this.initialBalance = initialBalance;
        this.requestCount = requestCount;
        this.seed = seed;
        this.ioDelayMillis = ioDelayMillis;
    }

    public LoadRunResult run() throws InterruptedException {
        InMemoryRepository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        List<AccountNumber> numbers = new ArrayList<>();
        for (int i = 1; i <= accountCount; i++) {
            AccountNumber number = accountNumber(i);
            numbers.add(number);
            repository.save(new DebitAccount(number, "Owner" + i, initialBalance));
        }
        double initialTotal = BankInvariant.totalBalance(repository.findAll());

        ExecutorService executor = OverloadExecutorFactory.bounded(2, 2, 20, "overload-worker-");
        ScheduledExecutorService monitorExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "overload-monitor");
            t.setDaemon(false);
            return t;
        });
        TransferProcessingStats stats = new TransferProcessingStats();
        ScheduledFuture<?> monitorTask = null;
        try {
            TransferDispatcher dispatcher = new TransferDispatcher(executor,
                    new TransferApplicationService(new RepositoryAccountAdapter(repository),
                            new TransferService(new NoCommission(), message -> {})), ioDelayMillis, stats);
            monitorTask = monitorExecutor.scheduleAtFixedRate(
                    new ScheduledBankMonitor(repository.findAll(), initialTotal, stats), 0, 1, TimeUnit.SECONDS);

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
                throw new IllegalStateException("Overload executor did not terminate");
            }
            long durationMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);

            List<TransferResult> results = TransferResultCollector.collect(requests, futures, 10);
            double finalTotal = BankInvariant.totalBalance(repository.findAll());
            List<String> sampleThreads = dispatcher.workerThreadNames().stream().limit(10).toList();
            return new LoadRunResult(
                    ExecutionMode.FIXED,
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
            if (!monitorExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                monitorExecutor.shutdownNow();
            }
            executor.shutdownNow();
        }
    }

    private static AccountNumber accountNumber(int index) {
        return new AccountNumber(String.format("%010d", index));
    }
}
