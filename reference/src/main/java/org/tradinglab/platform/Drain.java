package org.tradinglab.platform;



public final class Drain {
    private Drain() {}
    public static final class State {
        boolean open = true;
        int active;
    }
    public static boolean enter(State state) {
        synchronized (state) {
            if (!state.open) return false;
            state.active = Math.incrementExact(state.active);
            return true;
        }
    }
    public static void leave(State state) {
        synchronized (state) {
            if (state.active == 0) throw new IllegalStateException();
            state.active--;
        }
    }
    public static void stop(State state) {
        synchronized (state) { state.open = false; }
    }
    public static boolean drained(State state) {
        synchronized (state) { return !state.open && state.active == 0; }
    }
}
