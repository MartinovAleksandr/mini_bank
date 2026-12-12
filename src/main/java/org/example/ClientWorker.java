package org.example;

import bank.application.BankStatistics;
import bank.application.TransferService;
import bank.domain.BankAccount;

import java.util.Random;

public class ClientWorker implements Runnable {
    private final TransferService transferService;
    private final BankAccount first;
    private final BankAccount second;
    private final BankStatistics statistics;
    private final int operations;
    private final int maxAmount;
    private final Random random;
    private int completedOperations;

    public ClientWorker(TransferService transferService, BankAccount first, BankAccount second,
                        BankStatistics statistics, int operations, int maxAmount, Random random) {
        if (operations < 0) {
            throw new IllegalArgumentException("Operations must not be negative");
        }
        if (maxAmount <= 0) {
            throw new IllegalArgumentException("Max amount must be positive");
        }
        this.transferService = transferService;
        this.first = first;
        this.second = second;
        this.statistics = statistics;
        this.operations = operations;
        this.maxAmount = maxAmount;
        this.random = random;
    }

    @Override
    public void run() {
        for (int i = 0; i < operations; i++) {
            BankAccount from = random.nextBoolean() ? first : second;
            BankAccount to = from == first ? second : first;
            double amount = 1 + random.nextInt(maxAmount);
            try {
                transferService.transfer(from, to, amount);
                statistics.recordSuccess();
            } catch (RuntimeException failedOperation) {
                statistics.recordFailure();
            }
            completedOperations++;
        }
    }

    public int completedOperations() {
        return completedOperations;
    }
}
