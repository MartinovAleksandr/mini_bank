package bank.application;

import bank.domain.EntityNotFoundException;
import bank.domain.InsufficientFundsException;
import bank.domain.TransferLimitExceededException;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

public class TransferDispatcher {
    private final ExecutorService executor;
    private final TransferApplicationService transfers;
    private final TransferProcessingStats stats;
    private final Set<String> workerThreadNames = Collections.synchronizedSet(new LinkedHashSet<>());
    private final long ioDelayMillis;

    public TransferDispatcher(ExecutorService executor, TransferApplicationService transfers) {
        this(executor, transfers, 0, new TransferProcessingStats());
    }

    public TransferDispatcher(ExecutorService executor, TransferApplicationService transfers, long ioDelayMillis) {
        this(executor, transfers, ioDelayMillis, new TransferProcessingStats());
    }

    public TransferDispatcher(ExecutorService executor, TransferApplicationService transfers,
                              long ioDelayMillis, TransferProcessingStats stats) {
        this.executor = executor;
        this.transfers = transfers;
        this.ioDelayMillis = ioDelayMillis;
        this.stats = stats;
    }

    public Future<TransferResult> submit(TransferRequest request) {
        stats.recordReceived();
        Callable<TransferResult> task = () -> execute(request);
        try {
            Future<TransferResult> future = executor.submit(task);
            return future;
        } catch (RejectedExecutionException rejected) {
            stats.recordOverloadRejected();
            return CompletableFuture.completedFuture(new TransferResult(
                    request.id(),
                    TransferResultCategory.OVERLOAD_REJECTED,
                    "Executor overloaded: " + rejected.getClass().getSimpleName()));
        }
    }

    private TransferResult execute(TransferRequest request) {
        workerThreadNames.add(Thread.currentThread().getName());
        simulateIoDelay(request);
        try {
            transfers.transfer(request.from(), request.to(), request.amount());
            return new TransferResult(request.id(), TransferResultCategory.SUCCESS, "Transfer completed");
        } catch (InsufficientFundsException | TransferLimitExceededException | IllegalArgumentException
                | IllegalStateException | EntityNotFoundException businessError) {
            return new TransferResult(request.id(), TransferResultCategory.BUSINESS_REJECTED, businessError.getMessage());
        } catch (RuntimeException technicalError) {
            return new TransferResult(request.id(), TransferResultCategory.TECHNICAL_ERROR,
                    technicalError.getClass().getSimpleName() + ": " + technicalError.getMessage());
        } finally {
            stats.recordCompleted();
        }
    }

    private void simulateIoDelay(TransferRequest request) {
        long delay = Math.max(ioDelayMillis, request.processingDelayMillis());
        if (delay <= 0) {
            return;
        }
        try {
            Thread.sleep(delay);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted during simulated IO", interrupted);
        }
    }

    public int received() {
        return stats.received();
    }

    public int submitted() {
        return stats.received() - stats.overloadRejected();
    }

    public int overloadRejected() {
        return stats.overloadRejected();
    }

    public TransferProcessingStats stats() {
        return stats;
    }

    public Set<String> workerThreadNames() {
        return Set.copyOf(workerThreadNames);
    }
}
