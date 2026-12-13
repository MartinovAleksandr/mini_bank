package bank.application;

import java.util.Locale;

public class StatisticsMonitor implements Runnable {
    private final BankStatistics statistics;
    private final long intervalMillis;
    private final long startNanos;
    private volatile boolean running = true;

    public StatisticsMonitor(BankStatistics statistics, long intervalMillis, long startNanos) {
        this.statistics = statistics;
        this.intervalMillis = intervalMillis;
        this.startNanos = startNanos;
    }

    public void stop() {
        running = false;
    }

    public String snapshot() {
        long elapsedNanos = Math.max(1, System.nanoTime() - startNanos);
        double seconds = elapsedNanos / 1_000_000_000.0;
        double operationsPerSecond = statistics.totalAttempts() / seconds;
        return String.format(Locale.ROOT, "[STATISTICS] success=%d failed=%d operations/sec ~= %.2f",
                statistics.successfulTransfers(),
                statistics.failedTransfers(),
                operationsPerSecond);
    }

    @Override
    public void run() {
        while (running) {
            System.out.println(snapshot());
            try {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("[STATISTICS] stopped");
    }
}
