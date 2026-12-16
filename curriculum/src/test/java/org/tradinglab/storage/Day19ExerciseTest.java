package org.tradinglab.storage;

import java.io.*;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import java.util.*;
import org.tradinglab.storage.Journal.Event;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.storage.Snapshots.*;

@Timeout(10)
class Day19ExerciseTest {
    @Test void retainsImmutableViewsAndReplaysAfterCheckpoint(@TempDir Path dir) throws Exception {
        var versions = new Versioned();
        var mutable = new HashMap<>(Map.of("EUR/USD",4L));
        var snapshot = new Snapshot(1,mutable);
        mutable.put("EUR/USD",10L);
        put(versions,new Snapshot(0,Map.of()),2);
        put(versions,snapshot,2);
        var recovered = replay(snapshot,List.of(new Event(1,4),new Event(2,5)));
        put(versions,recovered,2);
        assertTrue(at(versions,0).isEmpty());
        assertEquals(4,at(versions,1).orElseThrow().values().get("EUR/USD"));
        assertEquals(new Snapshot(2,Map.of("EUR/USD",9L)),recovered);
        publish(dir.resolve("state"),recovered);
        assertEquals(recovered,load(dir.resolve("state")));
        assertThrows(IllegalArgumentException.class,() -> replay(snapshot,List.of(new Event(3,5))));
    }
}
