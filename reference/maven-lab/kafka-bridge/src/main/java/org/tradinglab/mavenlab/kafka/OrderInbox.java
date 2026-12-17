package org.tradinglab.mavenlab.kafka;

import org.tradinglab.mavenlab.core.OrderAccepted;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.WRITE;

// One local owner. The stored events are both the dedup keys and the projection.
final class OrderInbox implements AutoCloseable {
    private static final String FILE = "applied-orders.log";
    private static final int MAX_EVENTS = 4096;
    private final FileChannel owner;
    private final Path file;
    private final Map<String, OrderAccepted> events = new LinkedHashMap<>();
    private long units;

    private OrderInbox(FileChannel owner, Path file) throws IOException {
        this.owner = owner;
        this.file = file;
        if (Files.notExists(file)) return;
        if (Files.size(file) > MAX_EVENTS * 128L) throw new IOException("oversized order inbox");
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.US_ASCII)) {
                var event = OrderAccepted.decode(line);
                if (events.putIfAbsent(event.order().id(), event) != null || events.size() > MAX_EVENTS) {
                    throw new IOException("invalid order inbox history");
                }
                units = Math.addExact(units, event.order().units());
            }
        } catch (IllegalArgumentException | ArithmeticException invalid) {
            throw new IOException("invalid order inbox payload", invalid);
        }
    }

    static OrderInbox open(Path directory) throws IOException {
        var owner = FileChannel.open(directory.resolve("inbox.lock"), CREATE, WRITE);
        try {
            if (owner.tryLock() == null) throw new IOException("order inbox already owned");
            return new OrderInbox(owner, directory.resolve(FILE));
        } catch (IOException | RuntimeException | Error failure) {
            try {
                owner.close();
            } catch (IOException cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }

    boolean apply(OrderAccepted event) throws IOException {
        var id = event.order().id();
        var prior = events.get(id);
        if (prior != null) {
            if (!prior.equals(event)) throw new IllegalArgumentException("conflicting order event");
            return false;
        }
        if (events.size() == MAX_EVENTS) throw new IOException("order inbox is full");
        long updatedUnits = Math.addExact(units, event.order().units());
        persist(event);
        events.put(id, event);
        units = updatedUnits;
        return true;
    }

    private void persist(OrderAccepted event) throws IOException {
        Path pending = Files.createTempFile(file.getParent(), ".inbox-", ".pending");
        try {
            try (var writer = Files.newBufferedWriter(pending, StandardCharsets.US_ASCII)) {
                for (var earlier : events.values()) writer.write(earlier.encode());
                writer.write(event.encode());
            }
            try (var channel = FileChannel.open(pending, WRITE)) {
                channel.force(true);
            }
            Files.move(pending, file, ATOMIC_MOVE, REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(pending);
        }
    }

    int count() { return events.size(); }

    long units() { return units; }

    @Override
    public void close() throws IOException { owner.close(); }
}
