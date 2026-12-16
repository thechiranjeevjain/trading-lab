package org.tradinglab.assessment;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import org.tradinglab.concurrency.TaskGraph;
import org.tradinglab.storage.PositionalCopy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.assessment.TimedSystems.*;

@Timeout(10)
class Day42ExerciseTest {
    @Test void roundOneRejectsCyclesAndProducesStableOrder() {
        assertEquals(List.of("a","b","x"),schedule(Map.of("x",Set.of("a","b"),"b",Set.of(),"a",Set.of())));
        assertThrows(IllegalArgumentException.class,() -> schedule(Map.of("a",Set.of("a"))));
    }

    @Test void roundTwoCopiesOddTailAndPreservesDestinationOnFailure(@TempDir Path dir) throws Exception {
        var source = java.nio.file.Files.write(dir.resolve("source"), new byte[]{0,9,8,7,6});
        var dest = dir.resolve("dest");
        assertEquals(5,copy(source,dest,2,3));
        assertArrayEquals(new byte[]{0,9,8,7,6},java.nio.file.Files.readAllBytes(dest));
        assertThrows(IOException.class,() -> copy(dir.resolve("missing"),dest,2,3));
        assertArrayEquals(new byte[]{0,9,8,7,6},java.nio.file.Files.readAllBytes(dest));
    }
}
