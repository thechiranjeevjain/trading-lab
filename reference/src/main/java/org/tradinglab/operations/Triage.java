package org.tradinglab.operations;

import java.util.*;

public final class Triage {
    private Triage() {}
    public enum Cause { STORAGE_INTEGRITY, BACKPRESSURE, CONSUMER_LAG, UNKNOWN, NO_SIGNAL }
    public record Report(Cause hypothesis,Map<String,String> evidence,String proposedStep,boolean approvalRequired) {
        public Report { evidence = Map.copyOf(evidence); }
    }
    public static Report assess(Map<String,String> evidence) {
        var checked = new HashMap<String,String>();
        for (String key : List.of("checksum","depth","lag")) {
            if (evidence.get(key) != null) checked.put(key,evidence.get(key));
        }
        if ("false".equals(checked.get("checksum"))) return new Report(Cause.STORAGE_INTEGRITY,checked,
                "Inspect verified backup before proposing recovery",true);
        try {
            long depth = Long.parseLong(checked.get("depth"));
            long lag = Long.parseLong(checked.get("lag"));
            if (depth < 0 || lag < 0 || !"true".equals(checked.get("checksum"))) throw new IllegalArgumentException();
            if (depth >= 64) return new Report(Cause.BACKPRESSURE,checked,"Inspect admission and service rate",false);
            if (lag >= 100) return new Report(Cause.CONSUMER_LAG,checked,"Compare consumer offsets",false);
            return new Report(Cause.NO_SIGNAL,checked,"Collect another sample",false);
        } catch (IllegalArgumentException invalid) {
            return new Report(Cause.UNKNOWN,checked,"Collect authenticated evidence",false);
        }
    }
}
