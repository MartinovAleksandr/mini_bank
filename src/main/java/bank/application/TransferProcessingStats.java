package bank.application;

import java.util.concurrent.atomic.AtomicInteger;

public class TransferProcessingStats {
    private final AtomicInteger received = new AtomicInteger();
    private final AtomicInteger completed = new AtomicInteger();
    private final AtomicInteger overloadRejected = new AtomicInteger();

    public void recordReceived() {
        received.incrementAndGet();
    }

    public void recordCompleted() {
        completed.incrementAndGet();
    }

    public void recordOverloadRejected() {
        overloadRejected.incrementAndGet();
    }

    public int received() {
        return received.get();
    }

    public int completed() {
        return completed.get();
    }

    public int overloadRejected() {
        return overloadRejected.get();
    }

    public int pending() {
        int pending = received.get() - completed.get() - overloadRejected.get();
        return Math.max(pending, 0);
    }
}
