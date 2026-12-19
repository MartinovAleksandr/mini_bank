package bank;

import bank.application.VirtualThreadExperiment;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VirtualThreadExperimentTest {
    @Test
    void virtualThreadsHandleBlockingTasks() throws Exception {
        VirtualThreadExperiment.Result result = new VirtualThreadExperiment().compare(200, 50);
        assertEquals(200, result.taskCount());
        assertTrue(result.fixedMillis() > 0);
        assertTrue(result.virtualMillis() > 0);
    }
}
