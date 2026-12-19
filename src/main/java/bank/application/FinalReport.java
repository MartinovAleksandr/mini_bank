package bank.application;

import java.util.Map;

public record FinalReport(
        Map<TransferResultCategory, Integer> counts,
        Double totalBalance,
        boolean balanceAvailable,
        String balanceError,
        boolean complete) {
}
