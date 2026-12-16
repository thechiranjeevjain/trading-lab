package org.tradinglab.connectivity;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.connectivity.TradeProjection.*;

@Timeout(10)
class Day26ExerciseTest {
    @Test void resumesAndCommitsTransportOffsetsThroughDuplicateBusinessEvents() {
        var view = new View();
        var event = new Event("e1","EUR/USD",10);
        assertTrue(apply(view,0,event));
        assertFalse(apply(view,0,event));
        assertFalse(apply(view,1,event));
        assertEquals(10,position(view,"EUR/USD"));
        assertEquals(2,nextOffset(view));
        assertThrows(IllegalArgumentException.class,() -> apply(view,3,new Event("e2","EUR/USD",4)));
        assertThrows(IllegalArgumentException.class,() -> apply(view,2,new Event("e1","EUR/USD",4)));
        assertEquals(2,nextOffset(view));
    }
}
