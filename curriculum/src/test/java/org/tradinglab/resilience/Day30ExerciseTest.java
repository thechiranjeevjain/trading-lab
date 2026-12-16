package org.tradinglab.resilience;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.resilience.Fencing.*;

@Timeout(10)
class Day30ExerciseTest {
    @Test void newEpochFencesOldWritesAndStableRetryReturnsReceipt() {
        var resource = new Resource();
        assertThrows(IllegalStateException.class,() -> apply(resource,0,"x",1));
        long old = promote(resource);
        var receipt = apply(resource,old,"x",3);
        long next = promote(resource);
        assertThrows(IllegalStateException.class,() -> apply(resource,old,"y",6));
        assertEquals(receipt,apply(resource,next,"x",3));
        assertThrows(IllegalArgumentException.class,() -> apply(resource,next,"x",4));
        assertEquals(5,apply(resource,next,"z",2).total());
    }
}
