package org.tradinglab.exchange;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.exchange.PriceLevels.Book;

public final class OrderLifecycle {
    private OrderLifecycle() {}
    public record Location(Side side, long ticks) {}
    public static final class Session {
        final Book book = new Book();
        final Map<String, Location> active = new HashMap<>();

        public Book book() { return book; }
    }
    public static List<Trade> submit(Session session, Order order) { throw new UnsupportedOperationException("Day 04"); }
    public static long cancel(Session session, String id, long units) { throw new UnsupportedOperationException("Day 04"); }
    public static List<Order> seeded(long seed, int count) { throw new UnsupportedOperationException("Day 04"); }
}
