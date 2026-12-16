package org.tradinglab.assessment;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.assessment.StoryChecklist.*;

@Timeout(10)
class Day44ExerciseTest {
    @Test void highlightsMissingOwnershipAndEvidenceWithoutJudgingTruth() {
        assertEquals(List.of("ownership","alternative","outcome","evidence","lesson"),
                missing(Map.of("context","Synthetic project","decision","single owner","evidence"," ")));
        assertTrue(missing(Map.of("context","A","ownership","B","decision","C","alternative","D",
                "outcome","E","evidence","F","lesson","G")).isEmpty());
    }
}
