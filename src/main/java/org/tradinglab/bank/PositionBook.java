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
    public static Position book(Ledger ledger, Quote trade, long absoluteLimit) { throw new UnsupportedOperationException("Day 09"); }
    public static long marked(Position position, long markTicks) { throw new UnsupportedOperationException("Day 09"); }
}
