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
        if (client == null || client.isBlank() || side == null || units <= 0 || now < 0 || ttl <= 0
                || price.bid() <= 0 || price.ask() < price.bid()) throw new IllegalArgumentException();
        long expires = Math.addExact(now,ttl);
        long ticks = side == Side.BUY ? price.ask() : price.bid();
        Math.multiplyExact(units,ticks);
        desk.active.values().removeIf(quote -> now >= quote.expires());
        if (desk.active.size() >= 256) throw new IllegalStateException("too many live RFQs");
        var quote = new Quote(Math.incrementExact(desk.next),client,side,units,ticks,expires);
        desk.next = quote.id();
        desk.active.put(quote.id(),quote);
        return quote;
    }

    public static Optional<Quote> accept(Desk desk, long id, String client, long now) {
        if (now < 0) throw new IllegalArgumentException();
        var quote = desk.active.get(id);
        if (quote == null || !quote.client().equals(client)) return Optional.empty();
        if (now >= quote.expires()) {
            desk.active.remove(id);
            return Optional.empty();
        }
        return Optional.of(desk.active.remove(id));
    }
}
