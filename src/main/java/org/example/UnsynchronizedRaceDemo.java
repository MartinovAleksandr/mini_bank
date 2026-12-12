package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class UnsynchronizedRaceDemo {
    private static final int ACCOUNTS = 5;
    private static final int THREADS = 5;
    private static final int OPERATIONS = 200_000;
    private static final double INITIAL_BALANCE = 100_000;

    public static void main(String[] args) throws InterruptedException {
        for (int run = 1; run <= 5; run++) {
            List<UnsafeAccount> accounts = new ArrayList<>();
            for (int i = 0; i < ACCOUNTS; i++) {
                accounts.add(new UnsafeAccount(INITIAL_BALANCE));
            }
            double initialTotal = total(accounts);

            List<Thread> workers = new ArrayList<>();
            for (int i = 0; i < THREADS; i++) {
                Random random = new Random(100 + i);
                Thread worker = new Thread(() -> {
                    for (int operation = 0; operation < OPERATIONS; operation++) {
                        int fromIndex = random.nextInt(ACCOUNTS);
                        int toIndex = (fromIndex + 1 + random.nextInt(ACCOUNTS - 1)) % ACCOUNTS;
                        UnsafeAccount from = accounts.get(fromIndex);
                        UnsafeAccount to = accounts.get(toIndex);
                        from.balance -= 1;
                        to.balance += 1;
                    }
                });
                workers.add(worker);
            }

            workers.forEach(Thread::start);
            for (Thread worker : workers) {
                worker.join();
            }

            double finalTotal = total(accounts);
            System.out.printf("run=%d initial=%.0f final=%.0f diff=%.0f%n",
                    run, initialTotal, finalTotal, finalTotal - initialTotal);
        }
    }

    private static double total(List<UnsafeAccount> accounts) {
        double total = 0;
        for (UnsafeAccount account : accounts) {
            total += account.balance;
        }
        return total;
    }

    private static final class UnsafeAccount {
        private double balance;

        private UnsafeAccount(double balance) {
            this.balance = balance;
        }
    }
}
