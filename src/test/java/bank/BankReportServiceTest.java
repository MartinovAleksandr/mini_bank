package bank;

import bank.application.BankReportService;
import bank.domain.AccountNumber;
import bank.domain.Transaction;
import bank.domain.TransactionStatus;
import bank.domain.TransactionType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BankReportServiceTest {

    @Test
    void delegatesAggregations() {
        AccountNumber number = new AccountNumber("0000000001");
        List<Transaction> transactions = List.of(
                new Transaction(1L, TransactionType.TRANSFER, number, 100, TransactionStatus.SUCCESS),
                new Transaction(2L, TransactionType.TRANSFER, number, 50, TransactionStatus.SUCCESS)
        );
        BankReportService service = new BankReportService();

        Map<AccountNumber, Integer> counts = service.countByAccount(transactions);
        Map<AccountNumber, Double> totals = service.totalAmountByAccount(transactions);

        assertEquals(2, counts.get(number));
        assertEquals(150.0, totals.get(number), 0.0001);
    }
}
