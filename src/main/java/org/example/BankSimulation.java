package org.example;

import bank.application.BankMonitor;
import bank.application.BankStatistics;
import bank.application.StatisticsMonitor;
import bank.application.TransferService;
import bank.domain.AccountNumber;
import bank.domain.BankAccount;
import bank.domain.BankInvariant;
import bank.domain.DebitAccount;
import bank.domain.NoCommission;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class BankSimulation {
    public static final int ACCOUNT_COUNT = 5;
    public static final double INITIAL_BALANCE = 100_000;
    private static final int MAX_TRANSFER_AMOUNT = 100;

    private final List<BankAccount> accounts = new ArrayList<>();
    private final BankStatistics statistics = new BankStatistics();
    private final TransferService transferService = new TransferService(new NoCommission(), message -> {});
    private final int clientCount;
    private final int operationsPerClient;
    private final long monitorIntervalMillis;

    public BankSimulation(int clientCount, int operationsPerClient, long monitorIntervalMillis) {
        if (clientCount < 5) {
            throw new IllegalArgumentException("At least five clients are required");
        }
        if (operationsPerClient < 0) {
            throw new IllegalArgumentException("Operations must not be negative");
        }
        if (monitorIntervalMillis <= 0) {
            throw new IllegalArgumentException("Monitor interval must be positive");
        }
        this.clientCount = clientCount;
        this.operationsPerClient = operationsPerClient;
        this.monitorIntervalMillis = monitorIntervalMillis;

        for (int i = 1; i <= ACCOUNT_COUNT; i++) {
            accounts.add(new DebitAccount(accountNumber(i), "Owner" + i, INITIAL_BALANCE));
        }
    }

    public static AccountNumber accountNumber(int index) {
        return new AccountNumber(String.format("%010d", index));
    }

    public Report run(boolean withMonitors) throws InterruptedException {
        double initialTotal = BankInvariant.totalBalance(accounts);
        long startNanos = System.nanoTime();

        BankMonitor bankMonitor = new BankMonitor(accounts, initialTotal, monitorIntervalMillis);
        StatisticsMonitor statisticsMonitor = new StatisticsMonitor(
                statistics, monitorIntervalMillis, startNanos);
        Thread bankMonitorThread = new Thread(bankMonitor, "bank-monitor");
        Thread statisticsThread = new Thread(statisticsMonitor, "statistics-monitor");

        List<Thread> clients = new ArrayList<>();
        for (int i = 0; i < clientCount; i++) {
            BankAccount from = accounts.get(i % ACCOUNT_COUNT);
            BankAccount to = accounts.get((i + 1) % ACCOUNT_COUNT);
            Random random = new Random(1_000L + i);
            clients.add(new Thread(new ClientWorker(
                    transferService, from, to, statistics,
                    operationsPerClient, MAX_TRANSFER_AMOUNT, random), "client-" + (i + 1)));
        }

        if (withMonitors) {
            bankMonitorThread.start();
            statisticsThread.start();
        }
        for (Thread client : clients) {
            client.start();
        }
        for (Thread client : clients) {
            client.join();
        }

        bankMonitor.stop();
        statisticsMonitor.stop();
        bankMonitorThread.interrupt();
        statisticsThread.interrupt();
        if (withMonitors) {
            bankMonitorThread.join();
            statisticsThread.join();
        }

        double finalTotal = BankInvariant.totalBalance(accounts);
        return new Report(
                initialTotal,
                finalTotal,
                statistics.successfulTransfers(),
                statistics.failedTransfers(),
                statistics.totalAttempts(),
                BankInvariant.isPreserved(initialTotal, accounts));
    }

    public List<BankAccount> accounts() {
        return List.copyOf(accounts);
    }

    public record Report(double initialTotal,
                         double finalTotal,
                         int successfulTransfers,
                         int failedTransfers,
                         int totalAttempts,
                         boolean invariantPreserved) {
        public boolean allAttemptsAccountedFor() {
            return successfulTransfers + failedTransfers == totalAttempts;
        }
    }
}
