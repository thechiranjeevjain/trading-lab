package org.tradinglab.connectivity;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.connectivity.TransportSample.*;

@Timeout(10)
class Day27ExerciseTest {
    @Test void usesEventIdsAndSameClockDuration() {
        assertArrayEquals(new long[]{4,8},latencies(List.of(new Point(1,20,24),new Point(2,1,9))));
        assertThrows(IllegalArgumentException.class,() -> latencies(List.of(new Point(1,2,3),new Point(1,4,5))));
        assertThrows(IllegalArgumentException.class,() -> latencies(List.of(new Point(1,3,2))));
    }
}
