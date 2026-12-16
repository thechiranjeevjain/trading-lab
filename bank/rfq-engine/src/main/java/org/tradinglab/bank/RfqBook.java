package org.tradinglab.bank;

import java.util.*;
import org.tradinglab.common.Market.Side;
import org.tradinglab.bank.Pricing.Price;

public final class RfqBook {
    private RfqBook() {}
    public record Quote(long id, String client, Side clientSide, long units, long ticks, long expires) {}
    public static final class Desk {
        long next;
        final Map<Long,Quote> active = new HashMap<>();
    }
    public static Quote issue(Desk desk, String client, Side side, long units, Price price, long now, long ttl) {
        throw new UnsupportedOperationException("Day 08");
    }
    public static Optional<Quote> accept(Desk desk, long id, String client, long now) {
        throw new UnsupportedOperationException("Day 08");
    }
}
