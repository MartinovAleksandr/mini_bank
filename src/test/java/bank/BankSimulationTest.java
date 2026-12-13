package bank;

import org.example.BankSimulation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankSimulationTest {

    @Test
    void fiveClientsPreserveInvariantAndStopAllWorkers() throws InterruptedException {
        BankSimulation simulation = new BankSimulation(5, 500, 10);

        BankSimulation.Report report = simulation.run(true);

        assertEquals(500_000, report.initialTotal(), 1e-6);
        assertEquals(report.initialTotal(), report.finalTotal(), 1e-6);
        assertTrue(report.invariantPreserved());
        assertTrue(report.allAttemptsAccountedFor());
        assertEquals(2_500, report.totalAttempts());
        assertEquals(5, simulation.accounts().size());
    }

    @Test
    void requiresAtLeastFiveClients() {
        assertThrows(IllegalArgumentException.class, () -> new BankSimulation(4, 10, 10));
    }
}
