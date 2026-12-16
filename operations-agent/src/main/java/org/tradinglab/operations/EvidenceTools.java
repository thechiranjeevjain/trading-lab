package org.tradinglab.operations;

import java.util.*;

public final class EvidenceTools {
    private EvidenceTools() {}
    public record Evidence(boolean healthy,int queueDepth,long lag,boolean checksumOk,String lastLog) {}
    public static final class Session {
        final Evidence evidence;
        int callsLeft;

        public Session(Evidence evidence,int budget) {
            if (budget < 0) throw new IllegalArgumentException();
            this.evidence = Objects.requireNonNull(evidence);
            callsLeft = budget;
        }
    }
    public static Set<String> available() { throw new UnsupportedOperationException("Day 39"); }
    public static String query(Session session,String tool) { throw new UnsupportedOperationException("Day 39"); }
}
