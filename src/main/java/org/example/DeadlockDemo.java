package org.example;

public class DeadlockDemo {
    private static final Object ACCOUNT_A_LOCK = new Object();
    private static final Object ACCOUNT_B_LOCK = new Object();

    public static void main(String[] args) throws InterruptedException {
        Thread first = new Thread(
                () -> lockInOrder("thread-1", ACCOUNT_A_LOCK, "A", ACCOUNT_B_LOCK, "B"), "thread-1");
        Thread second = new Thread(
                () -> lockInOrder("thread-2", ACCOUNT_B_LOCK, "B", ACCOUNT_A_LOCK, "A"), "thread-2");
        first.setDaemon(true);
        second.setDaemon(true);

        first.start();
        second.start();
        first.join(1_000);
        second.join(1_000);

        if (first.isAlive() && second.isAlive()) {
            System.out.println("DEADLOCK DETECTED");
            System.out.println("thread-1 state=" + first.getState());
            System.out.println("thread-2 state=" + second.getState());
        } else {
            System.out.println("NO DEADLOCK");
        }
    }

    private static void lockInOrder(String threadName, Object firstLock, String firstAccount,
                                    Object secondLock, String secondAccount) {
        synchronized (firstLock) {
            System.out.println(threadName + " locked " + firstAccount);
            sleep(200);
            System.out.println(threadName + " waits for " + secondAccount);
            synchronized (secondLock) {
                System.out.println(threadName + " locked " + secondAccount);
            }
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
