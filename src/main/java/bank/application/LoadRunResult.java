package bank.application;

import java.util.List;
import java.util.Map;

public record LoadRunResult(
        ExecutionMode mode,
        int requestCount,
        int received,
        int submitted,
        int uniqueWorkerThreads,
        long durationMillis,
        Map<TransferResultCategory, Integer> counts,
        List<String> sampleWorkerThreads,
        double initialTotal,
        double finalTotal,
        boolean invariantPreserved) {
}
