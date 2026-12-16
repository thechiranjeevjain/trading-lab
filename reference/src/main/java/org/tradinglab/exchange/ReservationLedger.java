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
    public static void register(Ledger ledger, String client, long cash, long units) {
        if (cash < 0 || units < 0 || client == null || client.isBlank()
                || ledger.accounts.putIfAbsent(client,new Account(cash,units)) != null) throw new IllegalArgumentException();
    }

    public static Account balance(Ledger ledger, String client) {
        return Objects.requireNonNull(ledger.accounts.get(client), "unknown client");
    }

    public static boolean reserve(Ledger ledger, String client, Order order) {
        var account = balance(ledger, client);
        if (ledger.open.containsKey(order.id())) return false;
        long cash = account.cashTickUnits();
        long units = account.baseUnits();
        for (var held : ledger.open.values()) {
            if (!held.client().equals(client)) continue;
            if (held.side() == Side.BUY) cash -= Math.multiplyExact(held.ticks(), held.units());
            else units -= held.units();
        }
        boolean covers = order.side() == Side.BUY ? cash >= Math.multiplyExact(order.ticks(),order.units())
                : units >= order.units();
        if (covers) ledger.open.put(order.id(), new Reservation(client,order.side(),order.ticks(),order.units()));
        return covers;
    }

    public static void fill(Ledger ledger, String id, long ticks, long units) {
        var held = ledger.open.get(id);
        if (held == null || units <= 0 || units > held.units() || ticks <= 0
                || (held.side() == Side.BUY ? ticks > held.ticks() : ticks < held.ticks())) throw new IllegalArgumentException();
        var account = balance(ledger, held.client());
        long direction = held.side() == Side.BUY ? 1 : -1;
        long value = Math.multiplyExact(ticks,units);
        var next = new Account(Math.addExact(account.cashTickUnits(), -direction * value),
                Math.addExact(account.baseUnits(), direction * units));
        ledger.accounts.put(held.client(),next);
        if (units == held.units()) ledger.open.remove(id);
        else ledger.open.put(id,new Reservation(held.client(),held.side(),held.ticks(),held.units()-units));
    }

    public static void release(Ledger ledger, String id) {
        ledger.open.remove(id);
    }
}
