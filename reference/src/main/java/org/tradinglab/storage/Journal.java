package org.tradinglab.storage;

import java.io.*;
import java.nio.*;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32C;

public final class Journal {
    private Journal() {}
    public record Event(long seq,long delta) {}
    public record Replay(List<Event> events,long validBytes,boolean truncated) {}
    public static final int FRAME = 24;
    public static Replay read(Path file) throws IOException {
        if (Files.notExists(file)) return new Replay(List.of(),0,false);
        var events = new ArrayList<Event>();
        try (var in = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            while (true) {
                byte[] data = in.readNBytes(FRAME);
                long bytes = (long) events.size() * FRAME;
                if (data.length == 0) return new Replay(List.copyOf(events),bytes,false);
                if (data.length < FRAME) return new Replay(List.copyOf(events),bytes,true);
                var buffer = ByteBuffer.wrap(data);
                long sequence = buffer.getLong();
                long delta = buffer.getLong();
                if (sequence != events.size() + 1L || buffer.getLong() != checksum(data)) {
                    throw new IOException("invalid frame at byte " + bytes);
                }
                events.add(new Event(sequence,delta));
            }
        }
    }

    public static void append(Path file,Event event) throws IOException {
        // The caller owns the only writer and serializes open/append/recovery.
        var replay = read(file);
        if (event.seq() != replay.events().size() + 1L) throw new IllegalArgumentException("out of sequence");
        var frame = ByteBuffer.allocate(FRAME).putLong(event.seq()).putLong(event.delta());
        frame.putLong(checksum(frame.array())).flip();
        try (var channel = FileChannel.open(file,StandardOpenOption.CREATE,StandardOpenOption.WRITE)) {
            if (replay.truncated()) channel.truncate(replay.validBytes());
            channel.position(replay.validBytes());
            while (frame.hasRemaining()) channel.write(frame);
            channel.force(true);
        }
    }

    private static long checksum(byte[] data) {
        var crc = new CRC32C();
        crc.update(data,0,16);
        return crc.getValue();
    }
}
