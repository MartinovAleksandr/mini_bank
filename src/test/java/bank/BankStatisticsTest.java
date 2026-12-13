package bank;

import bank.application.BankStatistics;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BankStatisticsTest {

    @Test
    void countersStartAtZero() {
        BankStatistics statistics = new BankStatistics();

        assertEquals(0, statistics.successfulTransfers());
        assertEquals(0, statistics.failedTransfers());
        assertEquals(0, statistics.totalAttempts());
    }

    @Test
    void countersAreLosslessUnderContention() throws InterruptedException {
        BankStatistics statistics = new BankStatistics();
        int threads = 8;
        int perThread = 20_000;
        List<Thread> workers = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            Thread worker = new Thread(() -> {
                for (int i = 0; i < perThread; i++) {
                    if (i % 2 == 0) {
                        statistics.recordSuccess();
                    } else {
                        statistics.recordFailure();
                    }
                }
            }, "statistics-" + t);
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }

        assertEquals(threads * perThread / 2, statistics.successfulTransfers());
        assertEquals(threads * perThread / 2, statistics.failedTransfers());
        assertEquals(threads * perThread, statistics.totalAttempts());
    }
}
