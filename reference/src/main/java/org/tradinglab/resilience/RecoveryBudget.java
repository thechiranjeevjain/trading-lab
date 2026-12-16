package org.tradinglab.resilience;



public final class RecoveryBudget {
    private RecoveryBudget() {}
    public record Result(long acknowledgedMissing,long recoveryMillis,boolean withinTargets) {}
    public static Result evaluate(long primaryAck,long recovered,long failedAt,long resumedAt,long maxLost,long maxMillis) {
        if (primaryAck < 0 || recovered < 0 || failedAt < 0 || resumedAt < failedAt || maxLost < 0 || maxMillis < 0) {
            throw new IllegalArgumentException();
        }
        long missing = Math.max(0,primaryAck - recovered);
        long duration = resumedAt - failedAt;
        return new Result(missing,duration,missing <= maxLost && duration <= maxMillis);
    }
}
