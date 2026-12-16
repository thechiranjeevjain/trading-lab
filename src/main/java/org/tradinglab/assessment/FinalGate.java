package org.tradinglab.assessment;

import java.util.*;

public final class FinalGate {
    private FinalGate() {}
    public record Round(String name,int score,boolean safetyPassed,boolean observed) {}
    public record Grade(boolean passed,List<String> blockers) {}
    public static Grade grade(List<Round> rounds) { throw new UnsupportedOperationException("Day 45"); }
}
