package org.tradinglab.assessment;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.assessment.FinalGate.*;

@Timeout(10)
class Day45ExerciseTest {
    @Test void highScoreCannotHideUnobservedOrUnsafeEvidence() {
        var names = List.of("dsa","systems-i","systems-ii","debug","hld","hm","capstone");
        var passing = names.stream().map(n -> new Round(n,9,true,true)).toList();
        assertTrue(grade(passing).passed());
        assertEquals(List.of("dsa","systems-i","systems-ii","debug","hld","hm","capstone"),grade(List.of()).blockers());
        var mixed = new ArrayList<>(passing);
        mixed.set(0,new Round("dsa",12,true,false));
        mixed.set(6,new Round("capstone",12,false,true));
        assertEquals(new Grade(false,List.of("dsa","capstone")),grade(mixed));
    }
}
