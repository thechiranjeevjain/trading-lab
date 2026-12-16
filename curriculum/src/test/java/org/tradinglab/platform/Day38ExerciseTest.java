package org.tradinglab.platform;

import java.net.URI;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.platform.CloudGuard.*;

@Timeout(10)
class Day38ExerciseTest {
    @Test void refusesRemoteLookalikesAndUnapprovedChanges() {
        assertEquals(URI.create("http://127.0.0.1:5000"),mockEndpoint("http://127.0.0.1:5000"));
        assertThrows(IllegalArgumentException.class,() -> mockEndpoint("http://127.0.0.1.example.org:5000"));
        assertThrows(IllegalArgumentException.class,() -> mockEndpoint("http://user@127.0.0.1:5000"));
        assertFalse(approved(Set.of("sandboxVpc"),Set.of("sandboxVpc"),false));
        assertFalse(approved(Set.of("otherVpc"),Set.of("sandboxVpc"),true));
        assertTrue(approved(Set.of("sandboxVpc"),Set.of("sandboxVpc"),true));
    }
}
