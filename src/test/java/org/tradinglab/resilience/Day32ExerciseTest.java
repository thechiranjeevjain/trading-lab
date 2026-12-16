package org.tradinglab.resilience;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.resilience.RecoveryBudget.*;

@Timeout(10)
class Day32ExerciseTest {
    @Test void evaluatesRecoveryAgainstBothObjectives() {
        assertEquals(new Result(2,600,false),evaluate(10,8,100,700,1,700));
        assertEquals(new Result(0,600,true),evaluate(10,10,100,700,0,600));
        assertThrows(IllegalArgumentException.class,() -> evaluate(10,10,101,100,0,600));
    }
}
