package org.example;

import bank.application.ExecutionMode;
import bank.application.LoadRunResult;
import bank.application.TransferLoadSimulator;
import bank.application.TransferResultCategory;

import java.util.Locale;

public class ThreadPoolBankApplication {
    private static final int ACCOUNTS = 5;
    private static final double INITIAL_BALANCE = 100_000;
    private static final int REQUESTS = 1_000;
    private static final long SEED = 42L;
    private static final long IO_DELAY_MILLIS = 2L;

    public static void main(String[] args) throws Exception {
        String arg = args.length == 0 ? "all" : args[0];
        if ("all".equalsIgnoreCase(arg)) {
            runAll();
            return;
        }
        runOne(ExecutionMode.from(arg));
    }

    private static void runAll() throws Exception {
        for (ExecutionMode mode : ExecutionMode.values()) {
            runOne(mode);
            System.out.println();
        }
    }

    private static void runOne(ExecutionMode mode) throws InterruptedException {
        TransferLoadSimulator simulator = new TransferLoadSimulator(
                ACCOUNTS, INITIAL_BALANCE, REQUESTS, SEED, IO_DELAY_MILLIS);
        LoadRunResult result = simulator.run(mode);
        print(result);
    }

    private static void print(LoadRunResult result) {
        System.out.println("=== MODE: " + result.mode() + " ===");
        System.out.println("Requests: " + result.requestCount());
        System.out.println("Received/submitted: " + result.received() + "/" + result.submitted());
        System.out.println("Duration ms: " + result.durationMillis());
        System.out.println("Unique worker threads: " + result.uniqueWorkerThreads());
        System.out.println("Worker threads (sample): " + result.sampleWorkerThreads());
        System.out.println("Results: " + result.counts());
        System.out.println("SUCCESS=" + result.counts().get(TransferResultCategory.SUCCESS));
        System.out.println("BUSINESS_REJECTED=" + result.counts().get(TransferResultCategory.BUSINESS_REJECTED));
        System.out.println("TECHNICAL_ERROR=" + result.counts().get(TransferResultCategory.TECHNICAL_ERROR));
        System.out.println("OVERLOAD_REJECTED=" + result.counts().get(TransferResultCategory.OVERLOAD_REJECTED));
        System.out.printf(Locale.ROOT, "Initial total: %.0f%n", result.initialTotal());
        System.out.printf(Locale.ROOT, "Final total:   %.0f%n", result.finalTotal());
        System.out.println("Bank invariant: " + (result.invariantPreserved() ? "OK" : "BROKEN"));
    }
}
