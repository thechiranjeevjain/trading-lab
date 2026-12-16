package org.tradinglab.operations;

import java.util.*;

public final class Triage {
    private Triage() {}
    public enum Cause { STORAGE_INTEGRITY, BACKPRESSURE, CONSUMER_LAG, UNKNOWN, NO_SIGNAL }
    public record Report(Cause hypothesis,Map<String,String> evidence,String proposedStep,boolean approvalRequired) {
        public Report { evidence = Map.copyOf(evidence); }
    }
    public static Report assess(Map<String,String> evidence) { throw new UnsupportedOperationException("Day 40"); }
}
