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
import java.util.concurrent.atomic.AtomicInteger;

public class TransferDispatcher {
    private final ExecutorService executor;
    private final TransferApplicationService transfers;
    private final AtomicInteger received = new AtomicInteger();
    private final AtomicInteger submitted = new AtomicInteger();
    private final AtomicInteger overloadRejected = new AtomicInteger();
    private final Set<String> workerThreadNames = Collections.synchronizedSet(new LinkedHashSet<>());
    private final long ioDelayMillis;

    public TransferDispatcher(ExecutorService executor, TransferApplicationService transfers) {
        this(executor, transfers, 0);
    }

    public TransferDispatcher(ExecutorService executor, TransferApplicationService transfers, long ioDelayMillis) {
        this.executor = executor;
        this.transfers = transfers;
        this.ioDelayMillis = ioDelayMillis;
    }

    public Future<TransferResult> submit(TransferRequest request) {
        received.incrementAndGet();
        Callable<TransferResult> task = () -> execute(request);
        try {
            Future<TransferResult> future = executor.submit(task);
            submitted.incrementAndGet();
            return future;
        } catch (RejectedExecutionException rejected) {
            overloadRejected.incrementAndGet();
            return CompletableFuture.completedFuture(new TransferResult(
                    request.id(),
                    TransferResultCategory.OVERLOAD_REJECTED,
                    "Executor overloaded: " + rejected.getClass().getSimpleName()));
        }
    }

    private TransferResult execute(TransferRequest request) {
        workerThreadNames.add(Thread.currentThread().getName());
        simulateIoDelay();
        try {
            transfers.transfer(request.from(), request.to(), request.amount());
            return new TransferResult(request.id(), TransferResultCategory.SUCCESS, "Transfer completed");
        } catch (InsufficientFundsException | TransferLimitExceededException | IllegalArgumentException
                | IllegalStateException | EntityNotFoundException businessError) {
            return new TransferResult(request.id(), TransferResultCategory.BUSINESS_REJECTED, businessError.getMessage());
        } catch (RuntimeException technicalError) {
            return new TransferResult(request.id(), TransferResultCategory.TECHNICAL_ERROR,
                    technicalError.getClass().getSimpleName() + ": " + technicalError.getMessage());
        }
    }

    private void simulateIoDelay() {
        if (ioDelayMillis <= 0) {
            return;
        }
        try {
            Thread.sleep(ioDelayMillis);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted during simulated IO", interrupted);
        }
    }

    public int received() {
        return received.get();
    }

    public int submitted() {
        return submitted.get();
    }

    public int overloadRejected() {
        return overloadRejected.get();
    }

    public Set<String> workerThreadNames() {
        return Set.copyOf(workerThreadNames);
    }
}
