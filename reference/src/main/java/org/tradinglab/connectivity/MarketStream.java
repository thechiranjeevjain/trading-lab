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
    public static void publish(Feed feed,Update update) {
        if (update.seq() != (feed.latest == null ? 1 : Math.incrementExact(feed.latest.seq()))) {
            throw new IllegalArgumentException("stream gap");
        }
        feed.latest = update;
        feed.window.addLast(update);
        if (feed.window.size() > feed.capacity) feed.window.removeFirst();
    }

    public static Page poll(Feed feed,long after) {
        if (after < 0 || after > (feed.latest == null ? 0 : feed.latest.seq())) throw new IllegalArgumentException();
        if (feed.window.isEmpty()) return new Page(Optional.empty(),List.of());
        if (after < feed.window.getFirst().seq() - 1) return new Page(Optional.of(feed.latest),List.of());
        return new Page(Optional.empty(),feed.window.stream().filter(update -> update.seq() > after).toList());
    }
}
