package bank;

import bank.application.BankMonitor;
import bank.domain.AccountNumber;
import bank.domain.DebitAccount;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankMonitorTest {

    private static AccountNumber number(int value) {
        return new AccountNumber(String.format("%010d", value));
    }

    @Test
    void checkOnceReportsValidAndBrokenInvariant() {
        DebitAccount first = new DebitAccount(number(1), "Alice", 100);
        DebitAccount second = new DebitAccount(number(2), "Bob", 100);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));

            assertTrue(new BankMonitor(List.of(first, second), 200, 10).checkOnce());
            assertFalse(new BankMonitor(List.of(first, second), 300, 10).checkOnce());
        } finally {
            System.setOut(original);
        }

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("total=200 OK"));
        assertTrue(output.contains("total=200 ERROR"));
    }

    @Test
    void stopAndInterruptTerminateMonitorThread() throws InterruptedException {
        DebitAccount account = new DebitAccount(number(1), "Alice", 100);
        BankMonitor monitor = new BankMonitor(List.of(account), 100, 5);
        Thread thread = new Thread(monitor, "bank-monitor");

        thread.start();
        Thread.sleep(30);
        monitor.stop();
        thread.interrupt();
        thread.join(2_000);

        assertFalse(thread.isAlive());
    }
}
