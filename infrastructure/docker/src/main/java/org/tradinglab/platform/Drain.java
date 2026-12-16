package org.tradinglab.platform;



public final class Drain {
    private Drain() {}
    public static final class State {
        boolean open = true;
        int active;
    }
    public static boolean enter(State state) { throw new UnsupportedOperationException("Day 34"); }
    public static void leave(State state) { throw new UnsupportedOperationException("Day 34"); }
    public static void stop(State state) { throw new UnsupportedOperationException("Day 34"); }
    public static boolean drained(State state) { throw new UnsupportedOperationException("Day 34"); }
}
