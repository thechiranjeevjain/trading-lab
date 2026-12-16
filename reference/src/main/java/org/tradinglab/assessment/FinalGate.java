package org.tradinglab.assessment;

import java.util.*;

public final class FinalGate {
    private FinalGate() {}
    public record Round(String name,int score,boolean safetyPassed,boolean observed) {}
    public record Grade(boolean passed,List<String> blockers) {}
    public static Grade grade(List<Round> rounds) {
        var byName = new HashMap<String,Round>();
        for (var round : rounds) {
            if (round.score() < 0 || round.score() > 12 || byName.putIfAbsent(round.name(),round) != null) {
                throw new IllegalArgumentException("invalid or repeated round");
            }
        }
        var blockers = new ArrayList<String>();
        for (String name : List.of("dsa","systems-i","systems-ii","debug","hld","hm","capstone")) {
            var result = byName.get(name);
            if (result == null || !result.observed() || !result.safetyPassed() || result.score() < 9) blockers.add(name);
        }
        return new Grade(blockers.isEmpty(),List.copyOf(blockers));
    }
}
