package bank;

import bank.application.ScheduledBankMonitor;
import bank.application.TransferProcessingStats;
import bank.domain.AccountNumber;
import bank.domain.DebitAccount;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScheduledBankMonitorTest {

    @Test
    void snapshotShowsCountersAndInvariant() {
        TransferProcessingStats stats = new TransferProcessingStats();
        stats.recordReceived();
        stats.recordReceived();
        stats.recordCompleted();
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "A", 100);

        String line = new ScheduledBankMonitor(List.of(account), 100, stats).snapshotLine();

        assertTrue(line.contains("received=2"));
        assertTrue(line.contains("completed=1"));
        assertTrue(line.contains("pending=1"));
        assertTrue(line.contains("total=100"));
        assertTrue(line.contains("OK"));
    }
}
