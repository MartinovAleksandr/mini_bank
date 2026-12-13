package bank;

import bank.application.TransferService;
import bank.domain.AccountNumber;
import bank.domain.BankAccount;
import bank.domain.BankInvariant;
import bank.domain.DebitAccount;
import bank.domain.NoCommission;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class TransferConcurrencyTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void oppositeTransfersCompleteWithoutDeadlock() throws InterruptedException {
        BankAccount first = new DebitAccount(number(1), "Alice", 100_000);
        BankAccount second = new DebitAccount(number(2), "Bob", 100_000);
        TransferService transfers = new TransferService(new NoCommission(), message -> {});
        Thread firstToSecond = worker(() -> repeat(transfers, first, second, 3_000));
        Thread secondToFirst = worker(() -> repeat(transfers, second, first, 3_000));

        firstToSecond.start();
        secondToFirst.start();
        firstToSecond.join(10_000);
        secondToFirst.join(10_000);

        assertFalse(firstToSecond.isAlive());
        assertFalse(secondToFirst.isAlive());
        assertEquals(200_000, BankInvariant.totalBalance(List.of(first, second)), 0.0001);
    }

    @Test
    void parallelTransfersPreserveTotal() throws InterruptedException {
        BankAccount first = new DebitAccount(number(1), "Alice", 100_000);
        BankAccount second = new DebitAccount(number(2), "Bob", 100_000);
        BankAccount third = new DebitAccount(number(3), "Carol", 100_000);
        List<BankAccount> accounts = List.of(first, second, third);
        double initialTotal = BankInvariant.totalBalance(accounts);
        TransferService transfers = new TransferService(new NoCommission(), message -> {});

        List<Thread> workers = new ArrayList<>();
        workers.add(worker(() -> repeat(transfers, first, second, 2_000)));
        workers.add(worker(() -> repeat(transfers, first, second, 2_000)));
        workers.add(worker(() -> repeat(transfers, second, third, 2_000)));
        workers.add(worker(() -> repeat(transfers, first, third, 2_000)));
        startAndJoin(workers);

        assertEquals(initialTotal, BankInvariant.totalBalance(accounts), 0.0001);
    }

    private Thread worker(Runnable task) {
        return new Thread(task);
    }

    private void repeat(TransferService transfers, BankAccount from, BankAccount to, int count) {
        for (int i = 0; i < count; i++) {
            transfers.transfer(from, to, 10);
        }
    }

    private void startAndJoin(List<Thread> workers) throws InterruptedException {
        workers.forEach(Thread::start);
        for (Thread worker : workers) {
            worker.join();
        }
    }
}
