package org.tradinglab.common;



public final class Market {
    private Market() {}
    public enum Side { BUY, SELL }
    public record Order(String id, String symbol, Side side, long ticks, long units) {
        public Order { validate(id, symbol, side, ticks, units); }
    }
    public record Trade(long sequence, String maker, String taker, long ticks, long units) {
        public Trade { validateTrade(sequence, maker, taker, ticks, units); }
    }
    public static void validate(String id, String symbol, Side side, long ticks, long units) {
        throw new UnsupportedOperationException("Day 01");
    }

    public static void validateTrade(long sequence, String maker, String taker, long ticks, long units) {
        throw new UnsupportedOperationException("Day 01");
    }

    public static long quoteTickUnits(long ticks, long units) {
        throw new UnsupportedOperationException("Day 01");
    }
}
