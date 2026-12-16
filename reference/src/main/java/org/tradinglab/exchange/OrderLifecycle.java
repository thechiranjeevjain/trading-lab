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
    public static List<Trade> submit(Session session, Order order) {
        var trades = Matching.submit(session.book, order);
        for (var trade : trades) {
            var location = session.active.get(trade.maker());
            if (location != null && PriceLevels.at(session.book, location.side(), location.ticks()).stream()
                    .noneMatch(resting -> resting.id().equals(trade.maker()))) session.active.remove(trade.maker());
        }
        if (PriceLevels.at(session.book, order.side(), order.ticks()).stream().anyMatch(o -> o.id().equals(order.id()))) {
            session.active.put(order.id(), new Location(order.side(), order.ticks()));
        }
        return trades;
    }

    public static long cancel(Session session, String id, long units) {
        if (units <= 0) throw new IllegalArgumentException("positive cancel quantity required");
        var location = session.active.get(id);
        if (location == null) return 0;
        var levels = PriceLevels.levels(session.book, location.side());
        var replacement = new ArrayDeque<Order>();
        long cancelled = 0;
        for (Order order : levels.get(location.ticks())) {
            if (!order.id().equals(id)) {
                replacement.add(order);
                continue;
            }
            cancelled = Math.min(units, order.units());
            if (cancelled < order.units()) {
                replacement.add(new Order(id, order.symbol(), order.side(), order.ticks(), order.units() - cancelled));
            } else {
                session.active.remove(id);
            }
        }
        if (replacement.isEmpty()) levels.remove(location.ticks());
        else levels.put(location.ticks(), replacement);
        return cancelled;
    }

    public static List<Order> seeded(long seed, int count) {
        if (count < 0) throw new IllegalArgumentException("negative count");
        var random = new SplittableRandom(seed);
        var orders = new ArrayList<Order>();
        for (int i = 0; i < count; i++) {
            orders.add(new Order("S" + i, "EUR/USD", random.nextBoolean() ? Side.BUY : Side.SELL,
                    random.nextLong(110_000, 110_011), random.nextLong(1, 11)));
        }
        return List.copyOf(orders);
    }
}
