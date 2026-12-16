package org.tradinglab.platform;



public final class Probes {
    private Probes() {}
    public record State(boolean ownerAlive,boolean recovered,boolean storageReady,boolean draining) {}
    public record Status(boolean live,boolean ready) {}
    public static Status status(State state) {
        return new Status(state.ownerAlive(),state.ownerAlive() && state.recovered() && state.storageReady() && !state.draining());
    }
}
