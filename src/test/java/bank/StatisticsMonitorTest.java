package bank;

import bank.application.BankStatistics;
import bank.application.StatisticsMonitor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticsMonitorTest {

    @Test
    void snapshotContainsCurrentCounters() {
        BankStatistics statistics = new BankStatistics();
        statistics.recordSuccess();
        statistics.recordSuccess();
        statistics.recordFailure();
        StatisticsMonitor monitor = new StatisticsMonitor(statistics, 100, System.nanoTime());

        String line = monitor.snapshot();

        assertTrue(line.contains("[STATISTICS]"));
        assertTrue(line.contains("success=2"));
        assertTrue(line.contains("failed=1"));
        assertTrue(line.contains("operations/sec ~="));
    }

    @Test
    void stopAndInterruptTerminateMonitorThread() throws InterruptedException {
        BankStatistics statistics = new BankStatistics();
        StatisticsMonitor monitor = new StatisticsMonitor(statistics, 5, System.nanoTime());
        Thread thread = new Thread(monitor, "statistics-monitor");

        thread.start();
        Thread.sleep(30);
        monitor.stop();
        thread.interrupt();
        thread.join(2_000);

        assertFalse(thread.isAlive());
    }
}
