package org.tradinglab.bank;

import org.tradinglab.bank.VenueFeed.Best;

public final class Pricing {
    private Pricing() {}
    public record Price(long bid, long ask) {}
    public static Price quote(Best best, long units, long volatilityTicks, long inventoryUnits) {
        throw new UnsupportedOperationException("Day 07");
    }
}
