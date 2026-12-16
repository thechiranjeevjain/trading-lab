package org.tradinglab.benchmarks;

import java.util.*;

public final class Measurements {
    private Measurements() {}

    public static long percentile(long[] nanos,int percentile) {
        if (nanos.length == 0 || percentile < 1 || percentile > 100) throw new IllegalArgumentException();
        var sorted = nanos.clone();
        Arrays.sort(sorted);
        if (sorted[0] < 0) throw new IllegalArgumentException();
        int index = (int)((percentile * (long)sorted.length + 99) / 100) - 1;
        return sorted[index];
    }

    public static double rate(long completed,long elapsedNanos) {
        if (completed < 0 || elapsedNanos <= 0) throw new IllegalArgumentException();
        return completed * 1e9 / elapsedNanos;
    }
}
