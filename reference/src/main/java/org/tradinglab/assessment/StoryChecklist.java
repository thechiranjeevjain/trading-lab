package org.tradinglab.assessment;

import java.util.*;

public final class StoryChecklist {
    private StoryChecklist() {}

    public static List<String> missing(Map<String,String> story) {
        return List.of("context","ownership","decision","alternative","outcome","evidence","lesson")
                .stream().filter(key -> story.get(key) == null || story.get(key).isBlank()).toList();
    }
}
