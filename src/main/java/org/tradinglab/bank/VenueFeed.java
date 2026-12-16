package org.tradinglab.bank;

import java.util.*;

public final class VenueFeed {
    private VenueFeed() {}
    public record Tick(String venue, long sequence, long atMillis, long bid, long ask) {}
    public record Best(long bid, long ask) {}
    public static final class Feed {
        final Map<String, Tick> latest = new HashMap<>();
    }
    public static boolean ingest(Feed feed, Tick tick) { throw new UnsupportedOperationException("Day 06"); }
    public static Optional<Best> aggregate(Feed feed, long now, long maxAge) { throw new UnsupportedOperationException("Day 06"); }
}
