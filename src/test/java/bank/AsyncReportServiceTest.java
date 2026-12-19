package bank;

import bank.application.*;
import bank.domain.AccountNumber;
import bank.domain.DebitAccount;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AsyncReportServiceTest {

    @Test
    void combinesStatsAndBalance() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            AsyncReportService service = new AsyncReportService();
            List<TransferResult> results = List.of(
                    new TransferResult(1, TransferResultCategory.SUCCESS, "ok"),
                    new TransferResult(2, TransferResultCategory.BUSINESS_REJECTED, "no")
            );
            List<bank.domain.BankAccount> accounts = List.of(
                    new DebitAccount(new AccountNumber("0000000001"), "A", 100),
                    new DebitAccount(new AccountNumber("0000000002"), "B", 200)
            );

            FinalReport report = service.buildReport(results, accounts, executor);

            assertTrue(report.complete());
            assertTrue(report.balanceAvailable());
            assertEquals(300.0, report.totalBalance(), 0.0001);
            assertEquals(1, report.counts().get(TransferResultCategory.SUCCESS));
            assertEquals(1, report.counts().get(TransferResultCategory.BUSINESS_REJECTED));
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }
}
