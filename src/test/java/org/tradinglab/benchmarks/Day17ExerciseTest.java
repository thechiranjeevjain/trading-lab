package org.tradinglab.benchmarks;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.benchmarks.Measurements.*;

@Timeout(10)
class Day17ExerciseTest {
    @Test void reportsNearestRankAndDoesNotRewriteSamples() {
        long[] values = {9,1,5,2,100};
        assertEquals(1,percentile(values,1));
        assertEquals(5,percentile(values,50));
        assertEquals(100,percentile(values,99));
        assertArrayEquals(new long[]{9,1,5,2,100},values);
        assertEquals(500,rate(1000,2_000_000_000L),0.0001);
        assertThrows(IllegalArgumentException.class,() -> percentile(new long[0],99));
        assertThrows(IllegalArgumentException.class,() -> rate(3,0));
    }
}
