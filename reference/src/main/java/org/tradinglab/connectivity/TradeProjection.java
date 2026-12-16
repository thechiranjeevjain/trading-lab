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
    public static boolean apply(View view,long offset,Event event) {
        if (offset < 0 || event.eventId() == null || event.eventId().isBlank() || event.symbol() == null
                || event.symbol().isBlank()) throw new IllegalArgumentException();
        if (offset < view.nextOffset) return false;
        if (offset > view.nextOffset) throw new IllegalArgumentException("offset gap");
        var earlier = view.seen.get(event.eventId());
        if (earlier != null && !earlier.equals(event)) throw new IllegalArgumentException("ID conflict");
        long next = Math.incrementExact(offset);
        if (earlier == null) {
            view.positions.merge(event.symbol(),event.delta(),Math::addExact);
            view.seen.put(event.eventId(),event);
        }
        view.nextOffset = next;
        return earlier == null;
    }
    public static long position(View view,String symbol) { return view.positions.getOrDefault(symbol,0L); }
    public static long nextOffset(View view) { return view.nextOffset; }
}
