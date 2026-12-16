package org.tradinglab.application;



public final class ServiceMetrics {
    private ServiceMetrics() {}
    public record Counters(long offered,long rejected,long queueDepth,long consumerLag,long maxNanos) {}
    public static String encode(Counters counters) { throw new UnsupportedOperationException("Day 33"); }
}
