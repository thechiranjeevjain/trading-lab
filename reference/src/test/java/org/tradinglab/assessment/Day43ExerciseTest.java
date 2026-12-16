package org.tradinglab.assessment;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.assessment.DesignMath.*;

@Timeout(10)
class Day43ExerciseTest {
    @Test void sizesReplicatedRetentionAndRejectsOverflow() {
        assertEquals(1_728_000_000L,retentionBytes(100,100,86_400,2));
        assertThrows(ArithmeticException.class,() -> retentionBytes(Long.MAX_VALUE,100,1,1));
    }

    @Test void ranksEvidenceWithoutClaimingRootCause() {
        assertEquals(Hypothesis.MONITOR_CONTENTION,prioritize(new Signal(1,12,3,0,32)));
        assertEquals(Hypothesis.GC_PAUSE,prioritize(new Signal(1,1,3,120,32)));
        assertEquals(Hypothesis.PAGING,prioritize(new Signal(1,1,1100,90,32)));
        assertEquals(Hypothesis.INSUFFICIENT,prioritize(new Signal(1,1,3,0,32)));
    }
}
