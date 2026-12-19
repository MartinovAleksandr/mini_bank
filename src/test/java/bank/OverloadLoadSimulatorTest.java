package bank;

import bank.application.LoadRunResult;
import bank.application.OverloadLoadSimulator;
import bank.application.TransferResultCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OverloadLoadSimulatorTest {
    @Test
    void producesOverloadRejectionsAndPreservesInvariant() throws Exception {
        LoadRunResult result = new OverloadLoadSimulator(5, 100_000, 1_000, 42L, 10).run();
        assertEquals(1000, result.requestCount());
        assertTrue(result.counts().get(TransferResultCategory.OVERLOAD_REJECTED) > 0);
        assertEquals(1000, result.counts().values().stream().mapToInt(i -> i).sum());
        assertTrue(result.invariantPreserved());
    }
}
