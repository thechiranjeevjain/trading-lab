package org.tradinglab.bank;

import org.tradinglab.bank.VenueFeed.Best;

public final class Pricing {
    private Pricing() {}
    public record Price(long bid, long ask) {}
    public static Price quote(Best best, long units, long volatilityTicks, long inventoryUnits) {
        if (best == null || best.bid() <= 0 || best.bid() > best.ask() || units <= 0 || volatilityTicks < 0) {
            throw new IllegalArgumentException("invalid pricing inputs");
        }
        long increment = Math.addExact(Math.addExact(1, units / 100), volatilityTicks);
        long skew = inventoryUnits / 100;
        long bid = Math.subtractExact(Math.subtractExact(best.bid(), increment), skew);
        long ask = Math.subtractExact(Math.addExact(best.ask(), increment), skew);
        if (bid <= 0) throw new IllegalArgumentException("nonpositive quote");
        return new Price(bid,ask);
    }
}
