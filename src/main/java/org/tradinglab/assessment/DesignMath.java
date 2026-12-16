package org.tradinglab.assessment;



public final class DesignMath {
    private DesignMath() {}
    public record Signal(int runnable,int blocked,long pageFaultDelta,long majorGcMillis,long cpuPercent) {}
    public enum Hypothesis { MONITOR_CONTENTION, GC_PAUSE, PAGING, CPU_SATURATION, INSUFFICIENT }
    public static long retentionBytes(long eventsPerSecond,long meanBytes,long seconds,int copies) {
        throw new UnsupportedOperationException("Day 43");
    }

    public static Hypothesis prioritize(Signal sample) { throw new UnsupportedOperationException("Day 43"); }
}
