package org.tradinglab.bank;

import java.util.*;

public final class VenueFeed {
    private VenueFeed() {}
    public record Tick(String venue, long sequence, long atMillis, long bid, long ask) {}
    public record Best(long bid, long ask) {}
    public static final class Feed {
        final Map<String, Tick> latest = new HashMap<>();
    }
    public static boolean ingest(Feed feed, Tick tick) {
        if (tick.venue() == null || tick.venue().isBlank() || tick.sequence() <= 0 || tick.atMillis() < 0
                || tick.bid() <= 0 || tick.ask() < tick.bid()) return false;
        var before = feed.latest.get(tick.venue());
        if (before != null && (tick.sequence() <= before.sequence() || tick.atMillis() < before.atMillis())) return false;
        feed.latest.put(tick.venue(),tick);
        return true;
    }

    public static Optional<Best> aggregate(Feed feed, long now, long maxAge) {
        if (now < 0 || maxAge < 0) throw new IllegalArgumentException();
        long bid = 0, ask = Long.MAX_VALUE;
        for (Tick tick : feed.latest.values()) {
            if (tick.atMillis() > now || now - tick.atMillis() > maxAge) continue;
            bid = Math.max(bid,tick.bid());
            ask = Math.min(ask,tick.ask());
        }
        return bid == 0 || bid > ask ? Optional.empty() : Optional.of(new Best(bid,ask));
    }
}
