package bank;

import bank.domain.AccountNumber;
import bank.domain.DebitAccount;
import bank.domain.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BankAccountConcurrencyTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void concurrentDepositsAreNotLost() throws InterruptedException {
        DebitAccount account = new DebitAccount(number(1), "Alice", 0);
        int threads = 8;
        int perThread = 5_000;

        runWorkers(threads, () -> {
            for (int i = 0; i < perThread; i++) {
                account.deposit(1);
            }
        });

        assertEquals((double) threads * perThread, account.getBalance(), 0.0001);
    }

    @Test
    void concurrentWithdrawalsNeverOverdraw() throws InterruptedException {
        DebitAccount account = new DebitAccount(number(1), "Alice", 10_000);
        AtomicInteger successes = new AtomicInteger();
        int threads = 8;

        runWorkers(threads, () -> {
            for (int i = 0; i < 2_000; i++) {
                try {
                    account.withdraw(2);
                    successes.incrementAndGet();
                } catch (InsufficientFundsException expected) {
                    // account is empty
                }
            }
        });

        assertEquals(5_000, successes.get());
        assertEquals(0, account.getBalance(), 0.0001);
    }

    @Test
    void depositAndWithdrawKeepBalanceConsistent() throws InterruptedException {
        DebitAccount account = new DebitAccount(number(1), "Alice", 100_000);

        runWorkers(8, () -> {
            for (int i = 0; i < 5_000; i++) {
                account.deposit(1);
                account.withdraw(1);
            }
        });

        assertEquals(100_000, account.getBalance(), 0.0001);
    }

    private void runWorkers(int count, Runnable task) throws InterruptedException {
        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Thread worker = new Thread(task, "worker-" + i);
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }
    }
}
