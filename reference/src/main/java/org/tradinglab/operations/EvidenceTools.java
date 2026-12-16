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
    public static Set<String> available() {
        return Set.of("health","depth","lag","checksum","last_log");
    }

    public static String query(Session session,String tool) {
        synchronized (session) {
            if (session.callsLeft <= 0) throw new IllegalStateException("tool budget exhausted");
            session.callsLeft--;
            var evidence = session.evidence;
            return switch (tool) {
                case "health" -> Boolean.toString(evidence.healthy());
                case "depth" -> Integer.toString(evidence.queueDepth());
                case "lag" -> Long.toString(evidence.lag());
                case "checksum" -> Boolean.toString(evidence.checksumOk());
                case "last_log" -> evidence.lastLog().substring(0,Math.min(200,evidence.lastLog().length()));
                default -> throw new IllegalArgumentException("unknown read-only tool");
            };
        }
    }
}
