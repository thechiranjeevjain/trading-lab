package org.tradinglab.platform;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.platform.ProfileBudget.*;

@Timeout(10)
class Day35ExerciseTest {
    @Test void failsClosedForMissingLimitsAndOverBudget() {
        var limits = Map.of("app",256,"kafka",768);
        assertEquals(1024,totalMib(Set.of("app","kafka"),limits,1024));
        assertThrows(IllegalArgumentException.class,() -> totalMib(Set.of("app","kafka"),limits,1000));
        assertThrows(IllegalArgumentException.class,() -> totalMib(Set.of("x"),limits,1000));
    }
}
