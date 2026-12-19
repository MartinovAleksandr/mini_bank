package bank;

import bank.adapters.InMemoryAccountRepository;
import bank.adapters.RepositoryAccountAdapter;
import bank.application.*;
import bank.domain.AccountNumber;
import bank.domain.BankAccount;
import bank.domain.BankInvariant;
import bank.domain.DebitAccount;
import bank.domain.NoCommission;
import bank.adapters.InMemoryRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class TransferDispatcherTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void executesOneThousandMixedRequestsWithoutLosingAny() throws Exception {
        InMemoryRepository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        List<AccountNumber> numbers = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            AccountNumber accountNumber = number(i);
            numbers.add(accountNumber);
            repository.save(new DebitAccount(accountNumber, "Owner" + i, 100_000));
        }
        double initialTotal = BankInvariant.totalBalance(repository.findAll());

        ExecutorService executor = Executors.newFixedThreadPool(4);
        try {
            TransferDispatcher dispatcher = new TransferDispatcher(executor,
                    new TransferApplicationService(new RepositoryAccountAdapter(repository),
                            new TransferService(new NoCommission(), message -> {})), 0);
            List<TransferRequest> requests = TransferRequestFactory.mixedBatch(numbers, 1_000, 42L);
            List<Future<TransferResult>> futures = new ArrayList<>();
            for (TransferRequest request : requests) {
                futures.add(dispatcher.submit(request));
            }
            executor.shutdown();
            assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS));

            List<TransferResult> results = TransferResultCollector.collect(requests, futures, 5);
            assertEquals(1_000, dispatcher.received());
            assertEquals(1_000, dispatcher.submitted());
            assertEquals(1_000, results.size());
            assertEquals(1_000, TransferResultCollector.countByCategory(results).values().stream().mapToInt(i -> i).sum());
            assertTrue(dispatcher.workerThreadNames().stream().allMatch(name -> name.startsWith("pool-")));
            assertFalse(dispatcher.workerThreadNames().isEmpty());
            assertEquals(initialTotal, BankInvariant.totalBalance(repository.findAll()), 0.0001);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void returnsResultWhenTaskThrows() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            TransferApplicationService failing = new TransferApplicationService(new bank.ports.AccountRepository() {
                public java.util.Optional<BankAccount> findById(AccountNumber n) { throw new RuntimeException("boom"); }
                public java.util.List<BankAccount> findAll() { return List.of(); }
                public void save(BankAccount a) { }
                public boolean deleteById(AccountNumber n) { return false; }
            }, new TransferService(new NoCommission(), message -> {}));
            TransferDispatcher dispatcher = new TransferDispatcher(executor, failing, 0);
            TransferRequest request = new TransferRequest(1, number(1), number(2), 10);
            Future<TransferResult> future = dispatcher.submit(request);
            TransferResult result = future.get(5, TimeUnit.SECONDS);
            assertEquals(TransferResultCategory.TECHNICAL_ERROR, result.category());
            assertTrue(result.message().contains("boom"));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void timeoutProducesTechnicalErrorResult() throws Exception {
        InMemoryRepository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        repository.save(new DebitAccount(number(1), "A", 1000));
        repository.save(new DebitAccount(number(2), "B", 1000));
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            TransferDispatcher dispatcher = new TransferDispatcher(executor,
                    new TransferApplicationService(new RepositoryAccountAdapter(repository),
                            new TransferService(new NoCommission(), message -> {})), 0);
            TransferRequest slow = new TransferRequest(99, number(1), number(2), 10, 500);
            List<TransferRequest> requests = List.of(slow);
            List<Future<TransferResult>> futures = List.of(dispatcher.submit(slow));
            List<TransferResult> results = TransferResultCollector.collect(requests, futures, 0);
            assertEquals(1, results.size());
            assertEquals(TransferResultCategory.TECHNICAL_ERROR, results.get(0).category());
            assertTrue(results.get(0).message().contains("Timeout"));
        } finally {
            executor.shutdownNow();
        }
    }
}
