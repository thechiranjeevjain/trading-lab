package org.tradinglab.exchange;

import java.util.*;
import org.tradinglab.common.Market.*;

public final class PriceLevels {
    private PriceLevels() {}
    public static final class Book {
        final NavigableMap<Long, Deque<Order>> bids = new TreeMap<>(Comparator.reverseOrder());
        final NavigableMap<Long, Deque<Order>> asks = new TreeMap<>();
        final Set<String> seen = new HashSet<>();
        String symbol;
        long tradeSequence;
    }
    public static void add(Book book, Order order) { throw new UnsupportedOperationException("Day 02"); }
    public static OptionalLong best(Book book, Side side) { throw new UnsupportedOperationException("Day 02"); }
    public static List<Order> at(Book book, Side side, long ticks) { throw new UnsupportedOperationException("Day 02"); }
    static NavigableMap<Long, Deque<Order>> levels(Book book, Side side) { throw new UnsupportedOperationException("Day 02"); }
    static void acceptId(Book book, Order order) { throw new UnsupportedOperationException("Day 02"); }
    static void rest(Book book, Order order) { throw new UnsupportedOperationException("Day 02"); }
}
