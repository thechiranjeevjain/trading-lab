package org.tradinglab.exchange;

import java.util.*;
import org.tradinglab.common.Market.*;

public final class ReservationLedger {
    private ReservationLedger() {}
    public record Account(long cashTickUnits, long baseUnits) {}
    public record Reservation(String client, Side side, long ticks, long units) {}
    public static final class Ledger {
        final Map<String, Account> accounts = new HashMap<>();
        final Map<String, Reservation> open = new HashMap<>();
    }
    public static void register(Ledger ledger, String client, long cash, long units) { throw new UnsupportedOperationException("Day 05"); }
    public static boolean reserve(Ledger ledger, String client, Order order) { throw new UnsupportedOperationException("Day 05"); }
    public static void fill(Ledger ledger, String id, long ticks, long units) { throw new UnsupportedOperationException("Day 05"); }
    public static void release(Ledger ledger, String id) { throw new UnsupportedOperationException("Day 05"); }
    public static Account balance(Ledger ledger, String client) { throw new UnsupportedOperationException("Day 05"); }
}
