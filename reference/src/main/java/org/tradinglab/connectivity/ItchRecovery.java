package org.tradinglab.connectivity;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

/** Single-writer replay book for one configured stock locate in one synthetic session. */
public final class ItchRecovery {
    public enum Result { APPLIED, DUPLICATE, GAP, INVALID }

    public record Order(byte side, long remaining, long priceTicks) {
        public Order {
            if ((side != 'B' && side != 'S') || remaining <= 0 || remaining > 0xffff_ffffL
                    || priceTicks <= 0 || priceTicks > 0xffff_ffffL) {
                throw new IllegalArgumentException("Invalid resting order");
            }
        }
    }

    public record Snapshot(long sequence, Map<Long, Order> book) {
        public Snapshot {
            if (sequence < 0 || (sequence == 0 && !book.isEmpty())) {
                throw new IllegalArgumentException("Invalid snapshot watermark");
            }
            book = Map.copyOf(book);
        }
    }

    private final int stockLocate;
    private final Map<Long, Order> book = new HashMap<>();
    private long lastApplied;
    private long highestSeen;

    public ItchRecovery(int stockLocate) {
        if (stockLocate < 1 || stockLocate > 0xffff) {
            throw new IllegalArgumentException("Invalid stock locate");
        }
        this.stockLocate = stockLocate;
    }

    public Result accept(long sequence, byte[] payload) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Sequence must be positive");
        }
        if (sequence <= lastApplied) {
            return Result.DUPLICATE;
        }
        highestSeen = Math.max(highestSeen, sequence);
        if (sequence != lastApplied + 1) {
            return Result.GAP;
        }
        if (!apply(payload)) {
            return Result.INVALID;
        }
        lastApplied = sequence;
        return Result.APPLIED;
    }

    public boolean install(Snapshot snapshot) {
        if (snapshot.sequence() < highestSeen) {
            return false;
        }
        book.clear();
        book.putAll(snapshot.book());
        lastApplied = snapshot.sequence();
        highestSeen = snapshot.sequence();
        return true;
    }

    /** A stale view can be displayed diagnostically but is unsuitable for pricing. */
    public boolean isStale() {
        return lastApplied < highestSeen;
    }

    public long lastAppliedSequence() {
        return lastApplied;
    }

    public Snapshot view() {
        return new Snapshot(lastApplied, book);
    }

    private boolean apply(byte[] payload) {
        if (payload == null || payload.length < 3) {
            return false;
        }
        ByteBuffer frame = ByteBuffer.wrap(payload);
        if (Short.toUnsignedInt(frame.getShort(1)) != stockLocate) {
            return false;
        }
        return switch (frame.get(0)) {
            case 'A' -> payload.length == ItchAddFields.LENGTH && add(ItchAddFields.copying(payload, 0));
            case 'E' -> payload.length == 31 && execute(frame.getLong(11), Integer.toUnsignedLong(frame.getInt(19)));
            case 'D' -> payload.length == 19 && book.remove(frame.getLong(11)) != null;
            default -> false;
        };
    }

    private boolean add(ItchAddFields.Fields fields) {
        if ((fields.side() != 'B' && fields.side() != 'S') || fields.shares() == 0 || fields.priceTicks() == 0) {
            return false;
        }
        return book.putIfAbsent(fields.orderReference(),
                new Order(fields.side(), fields.shares(), fields.priceTicks())) == null;
    }

    private boolean execute(long orderReference, long shares) {
        Order order = book.get(orderReference);
        if (order == null || shares == 0 || shares > order.remaining()) {
            return false;
        }
        if (shares == order.remaining()) {
            book.remove(orderReference);
        } else {
            book.put(orderReference, new Order(order.side(), order.remaining() - shares, order.priceTicks()));
        }
        return true;
    }
}
