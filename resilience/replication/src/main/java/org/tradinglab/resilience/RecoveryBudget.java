package org.tradinglab.resilience;



public final class RecoveryBudget {
    private RecoveryBudget() {}
    public record Result(long acknowledgedMissing,long recoveryMillis,boolean withinTargets) {}
    public static Result evaluate(long primaryAck,long recovered,long failedAt,long resumedAt,long maxLost,long maxMillis) {
        throw new UnsupportedOperationException("Day 32");
    }
}
