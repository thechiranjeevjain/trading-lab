package org.tradinglab.benchmarks;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.benchmarks.JvmSample.*;

@Timeout(10)
class Day16ExerciseTest {
    @Test void separatesSignalsAndRejectsMissingDuration() {
        assertEquals(List.of("allocation pressure hypothesis","monitor contention hypothesis"),
                observations(new Sample(100_000_000,1_000_000_000,2)));
        assertTrue(observations(new Sample(1,100,0)).isEmpty());
        assertThrows(IllegalArgumentException.class,() -> observations(new Sample(0,0,0)));
    }
}
