package org.tradinglab.operations;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.operations.EvidenceTools.*;

@Timeout(10)
class Day39ExerciseTest {
    @Test void publishesOnlyReadOperationsAndEnforcesCallBudget() {
        assertEquals(Set.of("health","depth","lag","checksum","last_log"),available());
        var session = new Session(new Evidence(true,17,0,true,"redacted"),3);
        assertEquals("17",query(session,"depth"));
        assertThrows(IllegalArgumentException.class,() -> query(session,"restart"));
        assertEquals("true",query(session,"checksum"));
        assertThrows(IllegalStateException.class,() -> query(session,"health"));
    }
}
