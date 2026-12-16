package org.tradinglab.connectivity;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.connectivity.SessionGate.*;

@Timeout(10)
class Day25ExerciseTest {
    @Test void sequencesTransportAndSeparatelyDeduplicatesBusinessAction() {
        var session = new Session();
        assertEquals(Status.GAP,receive(session,2,"a",0,1));
        assertEquals(Status.ACCEPT,receive(session,1,"a",0,1));
        assertEquals(Status.DUPLICATE,receive(session,2,"a",0,1));
        assertEquals(Status.EXPIRED,receive(session,3,"b",1,1));
        assertEquals(Status.ACCEPT,receive(session,4,"c",1,2));
        assertEquals(Status.DUPLICATE,receive(session,4,"d",1,2));
    }
}
