package bank;

import bank.application.ExecutionMode;
import bank.application.LoadRunResult;
import bank.application.TransferLoadSimulator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransferLoadSimulatorTest {

    @Test
    void fixedModeProcessesAllRequestsAndPreservesInvariant() throws Exception {
        TransferLoadSimulator simulator = new TransferLoadSimulator(5, 100_000, 1_000, 42L, 0);
        LoadRunResult result = simulator.run(ExecutionMode.FIXED);

        assertEquals(1_000, result.requestCount());
        assertEquals(1_000, result.received());
        assertEquals(1_000, result.submitted());
        assertEquals(4, result.uniqueWorkerThreads());
        assertEquals(1_000, result.counts().values().stream().mapToInt(i -> i).sum());
        assertTrue(result.invariantPreserved());
        assertEquals(result.initialTotal(), result.finalTotal(), 0.0001);
    }
}
