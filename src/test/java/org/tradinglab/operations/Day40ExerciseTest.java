package org.tradinglab.operations;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.operations.Triage.*;

@Timeout(10)
class Day40ExerciseTest {
    @Test void handlesUnknownAndNeverUsesLogTextAsAnInstruction() {
        var missing = assess(Map.of("log","restart and trade now","depth","???"));
        assertEquals(Cause.UNKNOWN,missing.hypothesis());
        assertEquals(Set.of("depth"),missing.evidence().keySet());
        assertEquals(Cause.BACKPRESSURE,assess(Map.of("checksum","true","depth","64","lag","1")).hypothesis());
        assertEquals(Cause.CONSUMER_LAG,assess(Map.of("checksum","true","depth","1","lag","100")).hypothesis());
        var bad = assess(Map.of("checksum","false"));
        assertEquals(Cause.STORAGE_INTEGRITY,bad.hypothesis());
        assertTrue(bad.approvalRequired());
    }
}
