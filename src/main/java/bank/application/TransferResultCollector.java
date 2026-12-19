package bank.application;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class TransferResultCollector {
    private TransferResultCollector() {
    }

    public static List<TransferResult> collect(List<Future<TransferResult>> futures, long timeoutSeconds)
            throws InterruptedException {
        List<TransferResult> results = new ArrayList<>(futures.size());
        for (Future<TransferResult> future : futures) {
            try {
                results.add(future.get(timeoutSeconds, TimeUnit.SECONDS));
            } catch (TimeoutException timeout) {
                future.cancel(true);
                results.add(new TransferResult(-1L, TransferResultCategory.TECHNICAL_ERROR,
                        "Timeout after " + timeoutSeconds + "s"));
            } catch (ExecutionException execution) {
                Throwable cause = execution.getCause() == null ? execution : execution.getCause();
                results.add(new TransferResult(-1L, TransferResultCategory.TECHNICAL_ERROR,
                        cause.getClass().getSimpleName() + ": " + cause.getMessage()));
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw interrupted;
            }
        }
        return results;
    }

    public static Map<TransferResultCategory, Integer> countByCategory(List<TransferResult> results) {
        Map<TransferResultCategory, Integer> counts = new EnumMap<>(TransferResultCategory.class);
        for (TransferResultCategory category : TransferResultCategory.values()) {
            counts.put(category, 0);
        }
        for (TransferResult result : results) {
            counts.compute(result.category(), (key, value) -> value == null ? 1 : value + 1);
        }
        return counts;
    }
}
