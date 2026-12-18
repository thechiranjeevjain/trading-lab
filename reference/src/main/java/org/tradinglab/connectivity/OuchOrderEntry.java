package org.tradinglab.connectivity;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** One synthetic account and a toy loopback session carrying selected OUCH 5.0 payloads. */
public final class OuchOrderEntry {
    public enum Status { ACCEPTED, CANCELLED, LIMIT, CONFLICT, OUT_OF_ORDER, UNKNOWN_ORDER, MALFORMED, BOOK_UNAVAILABLE }

    record Enter(long reference, byte side, long quantity, long priceTicks, String clientOrderId) {}
    private record Receipt(Enter order, Status status) {}

    private final long limit;
    private final Map<Long, Long> openReservations = new HashMap<>();
    private final Map<Long, Receipt> receipts = new HashMap<>();
    private final Set<Long> cancelled = new HashSet<>();
    private long reserved;
    private long highestEnter;

    public OuchOrderEntry(long limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Negative limit");
        }
        this.limit = limit;
    }

    public long reserved() {
        return reserved;
    }

    public int openOrders() {
        return openReservations.size();
    }

    public Status accept(byte[] bytes) {
        return accept(bytes, true);
    }

    /** Apply the feed gate only to an unfamiliar valid Enter. Cancels and history remain available. */
    public Status accept(byte[] bytes, boolean bookAvailable) {
        if (bytes == null || bytes.length == 0) {
            return Status.MALFORMED;
        }
        ByteBuffer payload = ByteBuffer.wrap(bytes);
        return switch (payload.get(0)) {
            case 'O' -> {
                Enter order = decodeEnter(payload);
                yield order == null ? Status.MALFORMED : enter(order, bookAvailable);
            }
            case 'X' -> {
                if (bytes.length != 9 || payload.getInt(5) != 0 || payload.getInt(1) == 0) {
                    yield Status.MALFORMED;
                }
                yield cancel(Integer.toUnsignedLong(payload.getInt(1)));
            }
            default -> Status.MALFORMED;
        };
    }

    static Enter decodeEnter(ByteBuffer frame) {
        if (frame.remaining() != 47 || frame.get(0) != 'O' || frame.getShort(45) != 0
                || frame.get(26) != '0' || frame.get(27) != 'Y' || frame.get(28) != 'P'
                || frame.get(29) != 'N' || frame.get(30) != 'N') {
            return null;
        }
        long reference = Integer.toUnsignedLong(frame.getInt(1));
        byte side = frame.get(5);
        long quantity = Integer.toUnsignedLong(frame.getInt(6));
        long price = frame.getLong(18);
        String symbol = new String(frame.array(), 10, 8, StandardCharsets.US_ASCII);
        String clientId = new String(frame.array(), 31, 14, StandardCharsets.US_ASCII);
        if (reference == 0 || (side != 'B' && side != 'S') || quantity == 0 || quantity >= 1_000_000
                || price <= 0 || !symbol.equals("LAB     ") || !clientId.matches("[A-Z0-9]+ *")) {
            return null;
        }
        return new Enter(reference, side, quantity, price, clientId);
    }

    private Status enter(Enter order, boolean bookAvailable) {
        Receipt previous = receipts.get(order.reference());
        if (previous != null) {
            return previous.order().equals(order) ? previous.status() : Status.CONFLICT;
        }
        if (order.reference() <= highestEnter) {
            return Status.OUT_OF_ORDER;
        }
        if (!bookAvailable) {
            return Status.BOOK_UNAVAILABLE;
        }
        Status status = Status.LIMIT;
        if (order.priceTicks() <= (limit - reserved) / order.quantity()) {
            long amount = order.priceTicks() * order.quantity();
            openReservations.put(order.reference(), amount);
            reserved += amount;
            status = Status.ACCEPTED;
        }
        highestEnter = order.reference();
        receipts.put(order.reference(), new Receipt(order, status));
        return status;
    }

    private Status cancel(long reference) {
        Long amount = openReservations.remove(reference);
        if (amount != null) {
            reserved -= amount;
            cancelled.add(reference);
        }
        return cancelled.contains(reference) ? Status.CANCELLED : Status.UNKNOWN_ORDER;
    }

    public static ServerSocket listen() throws IOException {
        ServerSocket listener = new ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"));
        listener.setSoTimeout(5_000);
        return listener;
    }

    /** Serve one u16-length-prefixed payload and respond with one ASCII status line. */
    public void serveOne(ServerSocket listener) throws IOException {
        if (!listener.getInetAddress().isLoopbackAddress()) {
            throw new IllegalArgumentException("Synthetic lab requires loopback");
        }
        try (Socket peer = listener.accept()) {
            peer.setSoTimeout(5_000);
            DataInputStream input = new DataInputStream(peer.getInputStream());
            int length = input.readUnsignedShort();
            Status status = Status.MALFORMED;
            if (length == 9 || length == 47) {
                byte[] bytes = input.readNBytes(length);
                if (bytes.length == length) {
                    status = accept(bytes);
                }
            }
            peer.getOutputStream().write((status.name() + "\n").getBytes(StandardCharsets.US_ASCII));
        }
    }
}
