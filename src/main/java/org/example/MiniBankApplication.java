package org.example;

import java.util.Locale;

public class MiniBankApplication {
    private static final int CLIENTS = 5;
    private static final int OPERATIONS_PER_CLIENT = 50_000;
    private static final long MONITOR_INTERVAL_MILLIS = 50;

    public static void main(String[] args) throws InterruptedException {
        BankSimulation simulation = new BankSimulation(CLIENTS, OPERATIONS_PER_CLIENT, MONITOR_INTERVAL_MILLIS);

        BankSimulation.Report report = simulation.run(true);

        System.out.println();
        System.out.println("=== FINAL REPORT ===");
        System.out.printf(Locale.ROOT, "Initial total: %.0f%n", report.initialTotal());
        System.out.printf(Locale.ROOT, "Final total:   %.0f%n", report.finalTotal());
        System.out.println("Successful transfers: " + report.successfulTransfers());
        System.out.println("Failed transfers:     " + report.failedTransfers());
        System.out.println("Total attempts:       " + report.totalAttempts());
        System.out.println("Bank invariant: " + (report.invariantPreserved() ? "OK" : "BROKEN"));
        System.out.println("All workers stopped.");
    }
}
