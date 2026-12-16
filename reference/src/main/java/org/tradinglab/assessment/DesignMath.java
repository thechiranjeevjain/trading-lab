package org.tradinglab.assessment;



public final class DesignMath {
    private DesignMath() {}
    public record Signal(int runnable,int blocked,long pageFaultDelta,long majorGcMillis,long cpuPercent) {}
    public enum Hypothesis { MONITOR_CONTENTION, GC_PAUSE, PAGING, CPU_SATURATION, INSUFFICIENT }
    public static long retentionBytes(long eventsPerSecond,long meanBytes,long seconds,int copies) {
        if (eventsPerSecond < 0 || meanBytes <= 0 || seconds <= 0 || copies <= 0) throw new IllegalArgumentException();
        return Math.multiplyExact(Math.multiplyExact(eventsPerSecond,meanBytes),Math.multiplyExact(seconds,(long)copies));
    }

    public static Hypothesis prioritize(Signal sample) {
        if (sample.blocked() >= 4) return Hypothesis.MONITOR_CONTENTION;
        if (sample.majorGcMillis() >= 100) return Hypothesis.GC_PAUSE;
        if (sample.pageFaultDelta() >= 1000) return Hypothesis.PAGING;
        if (sample.runnable() >= 4 && sample.cpuPercent() >= 90) return Hypothesis.CPU_SATURATION;
        return Hypothesis.INSUFFICIENT;
    }
}
