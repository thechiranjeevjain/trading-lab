package org.tradinglab.platform;



public final class Rollout {
    private Rollout() {}
    public enum Action { WAIT, COMPLETE, ROLLBACK }
    public record Observation(int desired,int readyNew,boolean pending,boolean deadlineExceeded) {}
    public static Action assess(Observation observation) { throw new UnsupportedOperationException("Day 37"); }
}
