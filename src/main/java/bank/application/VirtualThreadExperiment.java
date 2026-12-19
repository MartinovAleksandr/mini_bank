package bank.application;

import java.util.concurrent.*;

public class VirtualThreadExperiment {

    public Result compare(int taskCount, long delayMillis) throws InterruptedException {
        long fixed = runFixed(taskCount, delayMillis);
        long virtual = runVirtual(taskCount, delayMillis);
        return new Result(taskCount, delayMillis, fixed, virtual);
    }

    private long runFixed(int taskCount, long delayMillis) throws InterruptedException {
        try (ExecutorService executor = Executors.newFixedThreadPool(20)) {
            return run(executor, taskCount, delayMillis);
        }
    }

    private long runVirtual(int taskCount, long delayMillis) throws InterruptedException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            return run(executor, taskCount, delayMillis);
        }
    }

    private long run(ExecutorService executor, int taskCount, long delayMillis) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(taskCount);
        long started = System.nanoTime();
        for (int i = 0; i < taskCount; i++) {
            executor.submit(() -> {
                try {
                    Thread.sleep(delayMillis);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        executor.shutdown();
        executor.awaitTermination(60, TimeUnit.SECONDS);
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
    }

    public record Result(int taskCount, long delayMillis, long fixedMillis, long virtualMillis) { }
}
