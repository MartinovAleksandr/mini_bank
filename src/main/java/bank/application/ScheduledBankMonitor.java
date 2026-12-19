package bank.application;

import bank.domain.BankAccount;
import bank.domain.BankInvariant;

import java.util.List;

public class ScheduledBankMonitor implements Runnable {
    private final List<BankAccount> accounts;
    private final double expectedTotal;
    private final TransferProcessingStats stats;

    public ScheduledBankMonitor(List<BankAccount> accounts, double expectedTotal, TransferProcessingStats stats) {
        this.accounts = accounts;
        this.expectedTotal = expectedTotal;
        this.stats = stats;
    }

    public String snapshotLine() {
        double total = BankInvariant.totalBalance(accounts);
        boolean ok = BankInvariant.isPreserved(expectedTotal, accounts);
        return String.format("[MONITOR] received=%d completed=%d pending=%d total=%.0f %s",
                stats.received(), stats.completed(), stats.pending(), total, ok ? "OK" : "ERROR");
    }

    @Override
    public void run() {
        System.out.println(snapshotLine());
    }
}
