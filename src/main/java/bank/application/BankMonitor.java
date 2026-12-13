package bank.application;

import bank.domain.BankAccount;
import bank.domain.BankInvariant;

import java.util.List;

public class BankMonitor implements Runnable {
    private static final double EPSILON = 1e-6;

    private final List<BankAccount> accounts;
    private final double expectedTotal;
    private final long intervalMillis;
    private volatile boolean running = true;

    public BankMonitor(List<BankAccount> accounts, double expectedTotal, long intervalMillis) {
        this.accounts = accounts;
        this.expectedTotal = expectedTotal;
        this.intervalMillis = intervalMillis;
    }

    public void stop() {
        running = false;
    }

    public boolean checkOnce() {
        double total = BankInvariant.totalBalance(accounts);
        boolean ok = Math.abs(total - expectedTotal) < EPSILON;
        System.out.printf("[MONITOR] total=%.0f %s%n", total, ok ? "OK" : "ERROR");
        return ok;
    }

    @Override
    public void run() {
        while (running) {
            checkOnce();
            try {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("[MONITOR] stopped");
    }
}
