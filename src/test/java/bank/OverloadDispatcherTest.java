package bank;

import bank.adapters.InMemoryRepository;
import bank.adapters.RepositoryAccountAdapter;
import bank.application.*;
import bank.domain.AccountNumber;
import bank.domain.BankAccount;
import bank.domain.BankInvariant;
import bank.domain.DebitAccount;
import bank.domain.NoCommission;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class OverloadDispatcherTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void overloadRejectsSomeRequestsButKeepsInvariant() throws Exception {
        InMemoryRepository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        List<AccountNumber> numbers = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            AccountNumber n = number(i);
            numbers.add(n);
            repository.save(new DebitAccount(n, "Owner" + i, 100_000));
        }
        double initialTotal = BankInvariant.totalBalance(repository.findAll());

        ExecutorService executor = OverloadExecutorFactory.bounded(1, 1, 20, "overload-");
        try {
            TransferDispatcher dispatcher = new TransferDispatcher(executor,
                    new TransferApplicationService(new RepositoryAccountAdapter(repository),
                            new TransferService(new NoCommission(), message -> {})), 5);
            List<TransferRequest> requests = TransferRequestFactory.mixedBatch(numbers, 200, 42L);
            List<Future<TransferResult>> futures = new ArrayList<>();
            for (TransferRequest request : requests) {
                futures.add(dispatcher.submit(request));
            }
            executor.shutdown();
            assertTrue(executor.awaitTermination(60, TimeUnit.SECONDS));
            List<TransferResult> results = TransferResultCollector.collect(requests, futures, 5);

            long overload = results.stream().filter(r -> r.category() == TransferResultCategory.OVERLOAD_REJECTED).count();
            long business = results.stream().filter(r -> r.category() == TransferResultCategory.BUSINESS_REJECTED).count();
            assertEquals(200, results.size());
            assertTrue(overload > 0);
            assertTrue(business > 0);
            assertEquals(overload, dispatcher.overloadRejected());
            assertEquals(initialTotal, BankInvariant.totalBalance(repository.findAll()), 0.0001);
        } finally {
            executor.shutdownNow();
        }
    }
}
