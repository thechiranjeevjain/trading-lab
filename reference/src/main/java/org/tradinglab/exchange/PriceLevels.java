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
    public static void add(Book book, Order order) {
        acceptId(book, order);
        rest(book, order);
    }

    public static OptionalLong best(Book book, Side side) {
        var prices = levels(book, side);
        return prices.isEmpty() ? OptionalLong.empty() : OptionalLong.of(prices.firstKey());
    }

    public static List<Order> at(Book book, Side side, long ticks) {
        var queue = levels(book, side).get(ticks);
        return queue == null ? List.of() : List.copyOf(queue);
    }

    static NavigableMap<Long, Deque<Order>> levels(Book book, Side side) {
        return Objects.requireNonNull(side) == Side.BUY ? book.bids : book.asks;
    }

    static void acceptId(Book book, Order order) {
        if (book.symbol != null && !book.symbol.equals(order.symbol())) {
            throw new IllegalArgumentException("different instrument");
        }
        if (!book.seen.add(order.id())) throw new IllegalArgumentException("duplicate ID");
        book.symbol = order.symbol();
    }

    static void rest(Book book, Order order) {
        levels(book, order.side()).computeIfAbsent(order.ticks(), ignored -> new ArrayDeque<>()).addLast(order);
    }
}
