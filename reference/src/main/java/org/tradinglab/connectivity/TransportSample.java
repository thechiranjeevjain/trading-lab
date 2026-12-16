package org.tradinglab.connectivity;

import java.util.*;

public final class TransportSample {
    private TransportSample() {}
    public record Point(long id,long sentNanos,long receivedNanos) {}
    public static long[] latencies(List<Point> points) {
        var samples = new long[points.size()];
        var ids = new HashSet<Long>();
        for (int i=0;i<samples.length;i++) {
            var point = points.get(i);
            long duration = point.receivedNanos() - point.sentNanos();
            if (!ids.add(point.id()) || duration < 0) throw new IllegalArgumentException("invalid point");
            samples[i] = duration;
        }
        return samples;
    }
}
