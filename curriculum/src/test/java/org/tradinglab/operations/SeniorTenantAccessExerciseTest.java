package org.tradinglab.operations;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.operations.TenantDiagnostics.*;
import static org.tradinglab.operations.TenantDiagnostics.Action.*;

class SeniorTenantAccessExerciseTest {
    @Test void onlyAnEntitledCallerMayReadItsOwnTenant() {
        var reader = new Caller("lab-a", true);
        assertTrue(allowed(reader, "lab-a", READ));
        assertFalse(allowed(reader, "lab-b", READ));
        assertFalse(allowed(new Caller("lab-a", false), "lab-a", READ));
    }

    @Test void absentIdentityAndMutationsAreDenied() {
        var reader = new Caller("lab-a", true);
        assertFalse(allowed(reader, "lab-a", RESTART));
        assertFalse(allowed(reader, "lab-a", null));
        assertFalse(allowed(null, "lab-a", READ));
        assertFalse(allowed(new Caller("", true), "", READ));
        assertFalse(allowed(new Caller(null, true), null, READ));
    }
}
