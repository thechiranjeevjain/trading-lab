package org.tradinglab.bank;

import java.util.*;
import org.tradinglab.common.Market.Side;
import org.tradinglab.bank.RfqBook.Quote;

public final class PositionBook {
    private PositionBook() {}
    public record Position(long baseUnits, long cashTickUnits) {}
    public static final class Ledger {
        Position position = new Position(0,0);
        final Map<Long,Quote> booked = new HashMap<>();
    }
    public static Position book(Ledger ledger, Quote trade, long absoluteLimit) {
        if (absoluteLimit < 0 || trade.id() <= 0 || trade.clientSide() == null || trade.units() <= 0 || trade.ticks() <= 0) {
            throw new IllegalArgumentException();
        }
        var existing = ledger.booked.get(trade.id());
        if (existing != null) {
            if (!existing.equals(trade)) throw new IllegalArgumentException("conflicting RFQ ID");
            return ledger.position;
        }
        long delta = trade.clientSide() == Side.BUY ? -trade.units() : trade.units();
        long base = Math.addExact(ledger.position.baseUnits(),delta);
        if (base < -absoluteLimit || base > absoluteLimit) throw new IllegalStateException("bank inventory limit");
        long cash = Math.subtractExact(ledger.position.cashTickUnits(),Math.multiplyExact(delta,trade.ticks()));
        ledger.position = new Position(base,cash);
        ledger.booked.put(trade.id(),trade);
        return ledger.position;
    }

    public static long marked(Position position, long markTicks) {
        if (markTicks <= 0) throw new IllegalArgumentException();
        return Math.addExact(position.cashTickUnits(),Math.multiplyExact(position.baseUnits(),markTicks));
    }
}
