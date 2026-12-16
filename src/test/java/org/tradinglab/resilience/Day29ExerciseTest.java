package org.tradinglab.resilience;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.tradinglab.storage.Journal;
import org.tradinglab.storage.Journal.Event;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.resilience.Replica.*;

@Timeout(10)
class Day29ExerciseTest {
    @Test void restartsAndCatchesUpWithoutDuplicating(@TempDir Path dir) throws Exception {
        var secondary = dir.resolve("secondary");
        var a = new Event(1,4);
        var b = new Event(2,-3);
        assertEquals(1,sync(secondary,List.of(a)));
        assertEquals(2,sync(secondary,List.of(a,b)));
        assertEquals(2,sync(secondary,List.of(a,b)));
        assertEquals(List.of(a,b),Journal.read(secondary).events());
        assertThrows(IOException.class,() -> sync(secondary,List.of(new Event(1,9),b)));
        assertThrows(IOException.class,() -> sync(secondary,List.of(a,b,new Event(4,5))));
    }
}
