package bank.application;

import bank.domain.BankAccount;
import bank.domain.BankInvariant;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class AsyncReportService {

    public FinalReport buildReport(List<TransferResult> results, List<BankAccount> accounts, Executor executor) {
        CompletableFuture<Map<TransferResultCategory, Integer>> statsFuture =
                CompletableFuture.supplyAsync(() -> TransferResultCollector.countByCategory(results), executor);
        CompletableFuture<Double> balanceFuture =
                CompletableFuture.supplyAsync(() -> BankInvariant.totalBalance(accounts), executor);

        CompletableFuture<FinalReport> combined = statsFuture.thenCombine(balanceFuture,
                (counts, total) -> new FinalReport(counts, total, true, null, true));

        CompletableFuture<FinalReport> recovered = combined.handle((report, error) -> {
            if (error == null) {
                return report;
            }
            Throwable cause = error.getCause() == null ? error : error.getCause();
            Map<TransferResultCategory, Integer> counts = statsFuture.isCompletedExceptionally()
                    ? Map.of()
                    : statsFuture.getNow(Map.of());
            boolean balanceOk = balanceFuture.isDone() && !balanceFuture.isCompletedExceptionally();
            Double balance = balanceOk ? balanceFuture.getNow(null) : null;
            return new FinalReport(
                    counts,
                    balance,
                    balanceOk,
                    cause.getClass().getSimpleName() + ": " + cause.getMessage(),
                    false);
        });

        return recovered.join();
    }
}
