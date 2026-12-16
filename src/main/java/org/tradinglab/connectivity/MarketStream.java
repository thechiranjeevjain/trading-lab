package org.tradinglab.connectivity;

import java.util.*;

public final class MarketStream {
    private MarketStream() {}
    public record Update(long seq,String quote) {}
    public record Page(Optional<Update> snapshot,List<Update> changes) {}
    public static final class Feed {
        final Deque<Update> window = new ArrayDeque<>();
        final int capacity;
        Update latest;

        public Feed(int capacity) {
            if (capacity <= 0) throw new IllegalArgumentException();
            this.capacity = capacity;
        }
    }
    public static void publish(Feed feed,Update update) { throw new UnsupportedOperationException("Day 28"); }
    public static Page poll(Feed feed,long after) { throw new UnsupportedOperationException("Day 28"); }
}
