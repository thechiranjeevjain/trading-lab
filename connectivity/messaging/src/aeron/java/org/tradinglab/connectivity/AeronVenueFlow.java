package org.tradinglab.connectivity;

import io.aeron.Publication;
import io.aeron.logbuffer.FragmentHandler;
import io.aeron.logbuffer.Header;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.function.Consumer;
import org.agrona.DirectBuffer;
import org.agrona.concurrent.UnsafeBuffer;
import org.tradinglab.exchange.DurableOrderFlow;
import org.tradinglab.exchange.DurableOrderFlow.Receipt;

/** Single-writer adapter for the synthetic Aeron request and reply streams. */
public final class AeronVenueFlow implements FragmentHandler {
    private static final int REQUEST_HEADER = Byte.BYTES + Long.BYTES;
    private static final int REPLY_ATTEMPTS = 8;

    private final ItchRecovery feed;
    private final OrderIngress orders;
    private final Publication replies;
    private long unpublishedReplies;

    public AeronVenueFlow(ItchRecovery feed, OuchOrderEntry orders, Publication replies) {
        this(feed, (message, bookAvailable) -> orders.accept(message, bookAvailable).name(), replies);
        Objects.requireNonNull(orders);
    }

    public static AeronVenueFlow forDurableOrders(ItchRecovery feed, DurableOrderFlow flow, Publication replies) {
        return forDurableOrders(feed, flow, replies, receipt -> {});
    }

    /** The observer runs after the durable result is available and before the Aeron reply is offered. */
    static AeronVenueFlow forDurableOrders(ItchRecovery feed, DurableOrderFlow flow, Publication replies,
                                           Consumer<Receipt> beforeReply) {
        return new AeronVenueFlow(feed, new AeronDurableOrderEntry(flow, beforeReply)::accept, replies);
    }

    private AeronVenueFlow(ItchRecovery feed, OrderIngress orders, Publication replies) {
        this.feed = Objects.requireNonNull(feed);
        this.orders = Objects.requireNonNull(orders);
        this.replies = Objects.requireNonNull(replies);
    }

    @Override
    public void onFragment(DirectBuffer buffer, int offset, int length, Header header) {
        if (length < REQUEST_HEADER) {
            return;
        }
        long correlation = buffer.getLong(offset + Byte.BYTES, ByteOrder.BIG_ENDIAN);
        int bodyOffset = offset + REQUEST_HEADER;
        int bodyLength = length - REQUEST_HEADER;
        String status = switch (buffer.getByte(offset)) {
            case 'F' -> feedStatus(buffer, bodyOffset, bodyLength);
            case 'O' -> bodyLength <= 47 ? orderStatus(copy(buffer, bodyOffset, bodyLength)) : "MALFORMED";
            default -> "MALFORMED";
        };
        reply(correlation, status);
    }

    public long unpublishedReplies() {
        return unpublishedReplies;
    }

    private String feedStatus(DirectBuffer buffer, int offset, int length) {
        if (length < Long.BYTES) {
            return "MALFORMED";
        }
        long sequence = buffer.getLong(offset, ByteOrder.BIG_ENDIAN);
        if (sequence < 1) {
            return "MALFORMED";
        }
        int size = length - Long.BYTES;
        // Preserve the sequence on an oversized payload so recovery can mark the feed stale.
        byte[] message = size <= ItchAddFields.LENGTH ? copy(buffer, offset + Long.BYTES, size) : new byte[0];
        return feed.accept(sequence, message).name();
    }

    private String orderStatus(byte[] message) {
        // TODO Day 28: require an initialized, current feed for a new Enter.
        // Pass the decision to OUCH so it can resolve prior receipts and cancels.
        throw new UnsupportedOperationException("Day 28 Aeron venue order admission");
    }

    private void reply(long correlation, String status) {
        byte[] payload = status.getBytes(StandardCharsets.US_ASCII);
        var buffer = new UnsafeBuffer(new byte[Long.BYTES + payload.length]);
        buffer.putLong(0, correlation, ByteOrder.BIG_ENDIAN);
        buffer.putBytes(Long.BYTES, payload);
        try {
            long position = AeronOffer.send(() -> replies.offer(buffer, 0, buffer.capacity()),
                    Thread::onSpinWait, REPLY_ATTEMPTS);
            if (position > 0) {
                return;
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
        // Request processing already happened. The caller may retry with the same business reference.
        unpublishedReplies++;
    }

    @FunctionalInterface
    private interface OrderIngress {
        String accept(byte[] message, boolean bookAvailable);
    }

    private static byte[] copy(DirectBuffer buffer, int offset, int length) {
        byte[] bytes = new byte[length];
        buffer.getBytes(offset, bytes);
        return bytes;
    }
}
