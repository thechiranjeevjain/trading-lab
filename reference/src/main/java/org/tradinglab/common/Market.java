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
        if (id == null || id.isBlank() || symbol == null || !symbol.matches("[A-Z]{3}/[A-Z]{3}")
                || side == null || ticks <= 0 || units <= 0) {
            throw new IllegalArgumentException("invalid order");
        }
        quoteTickUnits(ticks, units);
    }

    public static void validateTrade(long sequence, String maker, String taker, long ticks, long units) {
        if (sequence <= 0 || maker == null || maker.isBlank() || taker == null || taker.isBlank()
                || maker.equals(taker) || ticks <= 0 || units <= 0) {
            throw new IllegalArgumentException("invalid trade");
        }
        quoteTickUnits(ticks, units);
    }

    public static long quoteTickUnits(long ticks, long units) {
        if (ticks <= 0 || units <= 0) throw new IllegalArgumentException("positive ticks and units required");
        return Math.multiplyExact(ticks, units);
    }
}
