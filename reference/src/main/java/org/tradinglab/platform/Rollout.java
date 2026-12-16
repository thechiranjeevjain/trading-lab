package org.tradinglab.platform;



public final class Rollout {
    private Rollout() {}
    public enum Action { WAIT, COMPLETE, ROLLBACK }
    public record Observation(int desired,int readyNew,boolean pending,boolean deadlineExceeded) {}
    public static Action assess(Observation observation) {
        if (observation.desired() <= 0 || observation.readyNew() < 0) throw new IllegalArgumentException();
        if (!observation.pending() && observation.readyNew() >= observation.desired()) return Action.COMPLETE;
        return observation.deadlineExceeded() ? Action.ROLLBACK : Action.WAIT;
    }
}
