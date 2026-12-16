package org.tradinglab.platform;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.platform.Probes.*;

@Timeout(10)
class Day36ExerciseTest {
    @Test void transientUnreadyStatesDoNotDemandARestart() {
        assertEquals(new Status(true,true),status(new State(true,true,true,false)));
        assertEquals(new Status(true,false),status(new State(true,false,true,false)));
        assertEquals(new Status(true,false),status(new State(true,true,true,true)));
        assertEquals(new Status(true,false),status(new State(true,true,false,false)));
        assertEquals(new Status(false,false),status(new State(false,true,true,false)));
    }
}
