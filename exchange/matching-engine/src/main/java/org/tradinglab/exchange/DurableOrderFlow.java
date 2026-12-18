package org.tradinglab.exchange;

import org.tradinglab.common.Market.Order;
import org.tradinglab.common.Market.Side;
import org.tradinglab.concurrency.SingleWriter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Future;

import static org.tradinglab.common.Market.quoteTickUnits;

public final class DurableOrderFlow implements AutoCloseable {
    public static final String JOURNAL = "exchange-orders.wal";
    private static final String SYMBOL = "EUR/USD";
    private static final String BUYER = "lab-buyer";
    private static final String SELLER = "lab-seller";
    private static final String MAKER = "lab-maker";
    private static final long ASK = 110_004;
    private static final long MAKER_UNITS = 20;
    private static final long BUYER_CASH = 2_000_000;

    public record Command(long id, long limitTicks, long units) {
        public Command {
            if (id <= 0) throw new IllegalArgumentException("positive command ID required");
            quoteTickUnits(limitTicks, units);
        }
    }

    public record Receipt(long sequence, long commandId, long fillTicks, long filledUnits) {}
    public record Balances(long sequence, long fills, long buyerCash, long buyerUnits,
                           long sellerCash, long sellerUnits) {}

    /** The ingress cannot admit a new order until its market data is current. */
    public static final class BookUnavailable extends IllegalStateException {
        BookUnavailable() {
            super("market data unavailable for new orders");
        }
    }

    /** The authoritative journal rejected this writer's leadership epoch. */
    public static final class Fenced extends IllegalStateException {
        Fenced() {
            super("journal rejected the writer epoch or sequence");
        }
    }

    private final SingleWriter.Engine owner = new SingleWriter.Engine(16);
    private final OrderJournal log;
    private final State state;
    private boolean failed;

    private DurableOrderFlow(OrderJournal log, State state) {
        this.log = log;
        this.state = state;
    }

    private static final class State {
        final PriceLevels.Book book = new PriceLevels.Book();
        final ReservationLedger.Ledger ledger = new ReservationLedger.Ledger();
        final Map<Long, OrderJournal.Entry> receipts = new HashMap<>();

        State() {
            var maker = new Order(MAKER, SYMBOL, Side.SELL, ASK, MAKER_UNITS);
            ReservationLedger.register(ledger, BUYER, BUYER_CASH, 0);
            ReservationLedger.register(ledger, SELLER, 0, MAKER_UNITS);
            if (!ReservationLedger.reserve(ledger, SELLER, maker)) {
                throw new IllegalStateException("seed reservation failed");
            }
            PriceLevels.add(book, maker);
        }

        List<Receipt> orderedReceipts() {
            return receipts.values().stream().map(OrderJournal.Entry::receipt)
                    .sorted(Comparator.comparingLong(Receipt::sequence)).toList();
        }

        Balances balances() {
            var buyer = ReservationLedger.balance(ledger, BUYER);
            var seller = ReservationLedger.balance(ledger, SELLER);
            return new Balances(receipts.size(), book.tradeSequence, buyer.cashTickUnits(),
                    buyer.baseUnits(), seller.cashTickUnits(), seller.baseUnits());
        }
    }

    public static DurableOrderFlow open(Path directory) throws IOException {
        return open(OrderCommitLog.open(directory.resolve(JOURNAL)));
    }

    static DurableOrderFlow open(OrderJournal log) throws IOException {
        try {
            return new DurableOrderFlow(log, recover(log.read()));
        } catch (IOException | RuntimeException | Error failure) {
            try {
                log.close();
            } catch (IOException cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }

    static List<Receipt> replayedReceipts(List<OrderJournal.Entry> entries) throws IOException {
        return recover(entries).orderedReceipts();
    }

    private static State recover(List<OrderJournal.Entry> entries) throws IOException {
        throw new UnsupportedOperationException("Day 41 recover committed commands and receipts");
    }

    public Future<Receipt> submit(Command command) {
        return submit(command, true);
    }

    /** Resolve durable retries before applying the ingress gate to an unfamiliar command. */
    public Future<Receipt> submit(Command command, boolean allowNewOrder) {
        Objects.requireNonNull(command, "command");
        return owner.submit(ignored -> commit(command, allowNewOrder));
    }

    private Receipt commit(Command command, boolean allowNewOrder) {
        // Resolve a committed receipt or conflict before checking allowNewOrder.
        // A rejected new command when the feed is stale must leave its ID available for a later retry.
        throw new UnsupportedOperationException("Day 41 commit one risk-checked outcome before replying");
    }

    public Future<Balances> balances() {
        return owner.submit(ignored -> {
            requireHealthy();
            return state.balances();
        });
    }

    /** Snapshot of durable outcomes in commit order, including receipts the client may have missed. */
    public Future<List<Receipt>> committedReceipts() {
        return owner.submit(ignored -> {
            requireHealthy();
            return state.orderedReceipts();
        });
    }

    private void requireHealthy() {
        if (failed) throw new IllegalStateException("restart and replay required");
    }

    @Override
    public void close() throws IOException {
        owner.close();
        try {
            if (!owner.await(5_000)) throw new IOException("order owner is still stopping");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted while stopping order owner", interrupted);
        }
        log.close();
    }
}
