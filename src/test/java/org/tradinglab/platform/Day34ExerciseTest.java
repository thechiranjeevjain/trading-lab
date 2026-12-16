package org.tradinglab.platform;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.platform.Drain.*;

@Timeout(10)
class Day34ExerciseTest {
    @Test void refusesNewRequestsButLetsEarlierWorkFinish() {
        var state = new State();
        assertTrue(enter(state));
        stop(state);
        assertFalse(enter(state));
        assertFalse(drained(state));
        leave(state);
        assertTrue(drained(state));
        assertThrows(IllegalStateException.class,() -> leave(state));
    }
}
