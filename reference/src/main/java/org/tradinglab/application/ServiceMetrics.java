package org.tradinglab.application;



public final class ServiceMetrics {
    private ServiceMetrics() {}
    public record Counters(long offered,long rejected,long queueDepth,long consumerLag,long maxNanos) {}
    public static String encode(Counters counters) {
        if (counters.offered() < 0 || counters.rejected() < 0 || counters.rejected() > counters.offered()
                || counters.queueDepth() < 0 || counters.consumerLag() < 0 || counters.maxNanos() < 0) {
            throw new IllegalArgumentException();
        }
        return "# TYPE tradinglab_offered_total counter\ntradinglab_offered_total " + counters.offered()
                + "\n# TYPE tradinglab_rejected_total counter\ntradinglab_rejected_total " + counters.rejected()
                + "\n# TYPE tradinglab_queue_depth gauge\ntradinglab_queue_depth " + counters.queueDepth()
                + "\n# TYPE tradinglab_consumer_lag gauge\ntradinglab_consumer_lag " + counters.consumerLag()
                + "\n# TYPE tradinglab_sample_max_seconds gauge\ntradinglab_sample_max_seconds " + counters.maxNanos()/1e9 + "\n";
    }
}
