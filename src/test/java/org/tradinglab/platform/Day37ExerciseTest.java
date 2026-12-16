package org.tradinglab.platform;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.platform.Rollout.*;

@Timeout(10)
class Day37ExerciseTest {
    @Test void completesOnlyWhenNewRevisionIsReadyAndSettled() {
        assertEquals(Action.COMPLETE,assess(new Observation(2,2,false,false)));
        assertEquals(Action.WAIT,assess(new Observation(2,2,true,false)));
        assertEquals(Action.ROLLBACK,assess(new Observation(2,1,true,true)));
    }
}
