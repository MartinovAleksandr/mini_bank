package bank.application;

import bank.domain.*;

import java.util.List;
import java.util.Map;

public class BankReportService {
    private final BankReports reports = new BankReports();

    public Map<AccountNumber, Integer> countByAccount(List<Transaction> transactions) {
        return reports.countByAccount(transactions);
    }

    public Map<AccountNumber, Double> totalAmountByAccount(List<Transaction> transactions) {
        return reports.totalAmountByAccount(transactions);
    }
}
