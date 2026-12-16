package org.tradinglab.concurrency;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.concurrency.TaskGraph.*;

@Timeout(10)
class Day12ExerciseTest {
    @Test void rejectsCyclesAndMissingDependencies() {
        assertThrows(IllegalArgumentException.class,() -> order(Map.of("a",Set.of("b"),"b",Set.of("a"))));
        assertThrows(IllegalArgumentException.class,() -> order(Map.of("a",Set.of("absent"))));
        assertEquals(List.of("a","b"),order(Map.of("b",Set.of("a"),"a",Set.of())));
    }

    @Test void failureBlocksDescendantsWhileIndependentWorkFinishes() throws Exception {
        var jobs = Map.of("a",new Job(Set.of(),() -> { throw new IllegalStateException(); }),
                "b",new Job(Set.of("a"),() -> { fail("dependent ran"); return null; }),
                "c",new Job(Set.of(),() -> null));
        assertEquals(Map.of("a",Outcome.FAILED,"b",Outcome.BLOCKED,"c",Outcome.DONE),run(jobs,2));
        assertTrue(((ReentrantReadWriteLock)fairAccess()).isFair());
    }

    @Test void independentJobsCanRunTogether() throws Exception {
        var both = new CyclicBarrier(2);
        Callable<Void> work = () -> { both.await(2,TimeUnit.SECONDS); return null; };
        assertEquals(Map.of("a",Outcome.DONE,"b",Outcome.DONE),
                run(Map.of("a",new Job(Set.of(),work),"b",new Job(Set.of(),work)),2));
    }
}
