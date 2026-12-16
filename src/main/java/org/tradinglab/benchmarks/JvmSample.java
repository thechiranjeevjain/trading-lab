package org.tradinglab.benchmarks;

import java.util.*;

public final class JvmSample {
    private JvmSample() {}
    public record Sample(long allocatedBytes,long elapsedNanos,int blockedThreads) {}
    public static List<String> observations(Sample sample) { throw new UnsupportedOperationException("Day 16"); }
}
