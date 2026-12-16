package org.tradinglab.storage;

import java.util.*;
import java.util.concurrent.Callable;
import org.tradinglab.concurrency.TaskGraph;
import org.tradinglab.concurrency.TaskGraph.Outcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.storage.BackupWorkflow.*;

@Timeout(10)
class Day23ExerciseTest {
    @Test void publishesOnlyAfterVerifiedCopy() throws Exception {
        var trace = new ArrayList<String>();
        var outcome = run(() -> { trace.add("snapshot"); return null; },() -> { trace.add("copy"); return null; },
                () -> { trace.add("verify"); return null; },() -> { trace.add("publish"); return null; });
        assertEquals(List.of("snapshot","copy","verify","publish"),trace);
        assertEquals(Outcome.DONE,outcome.get("publish"));
        outcome = run(() -> null,() -> { throw new IllegalStateException(); },
                () -> { fail("checked failed copy"); return null; }, () -> { fail("published failed backup"); return null; });
        assertEquals(Outcome.FAILED,outcome.get("copy"));
        assertEquals(Outcome.BLOCKED,outcome.get("publish"));
    }
}
