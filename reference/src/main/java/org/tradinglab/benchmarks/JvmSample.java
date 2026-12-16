package org.tradinglab.benchmarks;

import java.util.*;

public final class JvmSample {
    private JvmSample() {}
    public record Sample(long allocatedBytes,long elapsedNanos,int blockedThreads) {}
    public static List<String> observations(Sample sample) {
        if (sample.allocatedBytes() < 0 || sample.elapsedNanos() <= 0 || sample.blockedThreads() < 0) {
            throw new IllegalArgumentException();
        }
        var note = new ArrayList<String>();
        if (sample.allocatedBytes() / (double)sample.elapsedNanos() >= 0.1) note.add("allocation pressure hypothesis");
        if (sample.blockedThreads() > 0) note.add("monitor contention hypothesis");
        return List.copyOf(note);
    }
}
