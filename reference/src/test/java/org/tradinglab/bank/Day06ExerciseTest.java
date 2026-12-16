package org.tradinglab.bank;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.bank.VenueFeed.*;

@Timeout(10)
class Day06ExerciseTest {
    @Test void filtersAgeAndOrderingAcrossVenues() {
        var feed = new Feed();
        assertTrue(ingest(feed,new Tick("A",2,10,99,105)));
        assertFalse(ingest(feed,new Tick("A",1,11,100,101)));
        assertTrue(ingest(feed,new Tick("B",1,12,102,104)));
        assertEquals(new Best(102,104),aggregate(feed,12,3).orElseThrow());
        assertTrue(aggregate(feed,16,3).isEmpty());
        assertEquals(new Best(99,105),aggregate(feed,11,3).orElseThrow());
    }

    @Test void invalidAndCrossedFeedsFailClosed() {
        var feed = new Feed();
        assertFalse(ingest(feed,new Tick("A",1,10,105,100)));
        ingest(feed,new Tick("A",2,10,105,110));
        ingest(feed,new Tick("B",1,10,100,104));
        assertTrue(aggregate(feed,10,0).isEmpty());
    }
}
