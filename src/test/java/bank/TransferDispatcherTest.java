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
import bank.ports.Repository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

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
}
