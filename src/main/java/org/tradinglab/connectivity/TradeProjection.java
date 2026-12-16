package org.tradinglab.connectivity;

import java.util.*;

public final class TradeProjection {
    private TradeProjection() {}
    public record Event(String eventId,String symbol,long delta) {}
    public static final class View {
        final Map<String,Event> seen = new HashMap<>();
        final Map<String,Long> positions = new HashMap<>();
        long nextOffset;
    }
    public static boolean apply(View view,long offset,Event event) { throw new UnsupportedOperationException("Day 26"); }
    public static long position(View view,String symbol) { throw new UnsupportedOperationException("Day 26"); }
    public static long nextOffset(View view) { throw new UnsupportedOperationException("Day 26"); }
}
