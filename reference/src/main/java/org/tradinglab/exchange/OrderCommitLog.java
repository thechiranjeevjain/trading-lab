package org.tradinglab.exchange;

import org.tradinglab.exchange.DurableOrderFlow.Command;
import org.tradinglab.exchange.DurableOrderFlow.Receipt;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32C;

// One frame holds the input and the corresponding durable receipt.
final class OrderCommitLog implements OrderJournal {
    private static final int VERSION = 0x4f524431; // ORD1
    private static final int FRAME = 2 * Integer.BYTES + 5 * Long.BYTES;
    private final FileChannel channel;

    private OrderCommitLog(FileChannel channel) {
        this.channel = channel;
    }

    static OrderCommitLog open(Path file) throws IOException {
        var channel = FileChannel.open(file, StandardOpenOption.CREATE,
                StandardOpenOption.READ, StandardOpenOption.WRITE);
        try {
            if (channel.tryLock() == null) throw new IOException("order journal already has an owner");
            return new OrderCommitLog(channel);
        } catch (OverlappingFileLockException busy) {
            var failure = new IOException("order journal already has an owner", busy);
            closeAfterFailure(channel, failure);
            throw failure;
        } catch (IOException | RuntimeException | Error failure) {
            closeAfterFailure(channel, failure);
            throw failure;
        }
    }

    private static void closeAfterFailure(FileChannel channel, Throwable failure) {
        try {
            channel.close();
        } catch (IOException cleanup) {
            failure.addSuppressed(cleanup);
        }
    }

    @Override
    public List<Entry> read() throws IOException {
        var entries = new ArrayList<Entry>();
        var frame = ByteBuffer.allocate(FRAME);
        channel.position(0);
        while (true) {
            int count = channel.read(frame);
            if (count < 0) {
                if (frame.position() > 0) {
                    channel.truncate((long) entries.size() * FRAME);
                    channel.force(true);
                }
                return entries;
            }
            if (count == 0) throw new IOException("no progress reading the order journal");
            if (frame.hasRemaining()) continue;
            entries.add(decode(frame.flip()));
            frame.clear();
        }
    }

    static Entry decode(ByteBuffer frame) throws IOException {
        if (frame.remaining() != FRAME || frame.getInt(0) != VERSION || frame.getInt(FRAME - Integer.BYTES) != checksum(frame)) {
            throw new IOException("invalid order journal frame");
        }
        frame.getInt();
        long sequence = frame.getLong();
        try {
            var command = new Command(frame.getLong(), frame.getLong(), frame.getLong());
            return new Entry(command, new Receipt(sequence, command.id(), frame.getLong(), command.units()));
        } catch (IllegalArgumentException | ArithmeticException invalid) {
            throw new IOException("invalid committed command", invalid);
        }
    }

    static ByteBuffer encode(Entry entry) {
        var command = entry.command();
        var receipt = entry.receipt();
        var frame = ByteBuffer.allocate(FRAME);
        frame.putInt(VERSION).putLong(receipt.sequence()).putLong(command.id())
                .putLong(command.limitTicks()).putLong(command.units()).putLong(receipt.fillTicks());
        return frame.putInt(checksum(frame)).flip();
    }

    @Override
    public void append(Entry entry) throws IOException {
        var frame = encode(entry);
        while (frame.hasRemaining()) {
            if (channel.write(frame) <= 0) throw new IOException("no progress writing the order journal");
        }
        channel.force(true);
    }

    private static int checksum(ByteBuffer frame) {
        var crc = new CRC32C();
        crc.update(frame.array(), 0, FRAME - Integer.BYTES);
        return (int) crc.getValue();
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }
}
