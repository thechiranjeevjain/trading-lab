package org.tradinglab.connectivity;

import java.util.*;

public final class TransportSample {
    private TransportSample() {}
    public record Point(long id,long sentNanos,long receivedNanos) {}
    public static long[] latencies(List<Point> points) { throw new UnsupportedOperationException("Day 27"); }
}
