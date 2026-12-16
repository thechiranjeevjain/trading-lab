package org.tradinglab.exchange;

import java.util.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.exchange.PriceLevels.Book;

public final class Matching {
    private Matching() {}

    public static List<Trade> submit(Book book, Order incoming) {
        PriceLevels.acceptId(book, incoming);
        var opposite = PriceLevels.levels(book, incoming.side() == Side.BUY ? Side.SELL : Side.BUY);
        var trades = new ArrayList<Trade>();
        long remaining = incoming.units();
        while (remaining > 0 && !opposite.isEmpty()) {
            var level = opposite.firstEntry();
            long ticks = level.getKey();
            if (incoming.side() == Side.BUY ? ticks > incoming.ticks() : ticks < incoming.ticks()) break;
            var fifo = level.getValue();
            Order maker = fifo.removeFirst();
            long filled = Math.min(remaining, maker.units());
            trades.add(new Trade(++book.tradeSequence, maker.id(), incoming.id(), ticks, filled));
            remaining -= filled;
            if (filled < maker.units()) {
                fifo.addFirst(new Order(maker.id(), maker.symbol(), maker.side(), ticks, maker.units() - filled));
            }
            if (fifo.isEmpty()) opposite.pollFirstEntry();
        }
        if (remaining > 0) {
            PriceLevels.rest(book, new Order(incoming.id(), incoming.symbol(), incoming.side(), incoming.ticks(), remaining));
        }
        return List.copyOf(trades);
    }
}
