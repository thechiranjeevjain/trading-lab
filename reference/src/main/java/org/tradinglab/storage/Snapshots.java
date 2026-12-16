package org.tradinglab.storage;

import java.io.*;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import java.util.*;
import org.tradinglab.storage.Journal.Event;

public final class Snapshots {
    private Snapshots() {}
    public record Snapshot(long seq,Map<String,Long> values) {
        public Snapshot { values = Map.copyOf(values); }
    }
    public static final class Versioned {
        final NavigableMap<Long,Snapshot> versions = new TreeMap<>();
    }
    public static void put(Versioned versions, Snapshot snapshot, int keep) {
        synchronized (versions) {
            if (keep <= 0 || snapshot.seq() < 0 || !versions.versions.isEmpty()
                    && snapshot.seq() <= versions.versions.lastKey()) throw new IllegalArgumentException();
            versions.versions.put(snapshot.seq(),snapshot);
            while (versions.versions.size() > keep) versions.versions.pollFirstEntry();
        }
    }

    public static Optional<Snapshot> at(Versioned versions,long seq) {
        synchronized (versions) {
            var version = versions.versions.floorEntry(seq);
            return version == null ? Optional.empty() : Optional.of(version.getValue());
        }
    }

    public static Snapshot replay(Snapshot snapshot,List<Event> events) {
        var next = new HashMap<>(snapshot.values());
        long seq = snapshot.seq();
        for (var event : events) {
            if (event.seq() <= snapshot.seq()) continue;
            if (event.seq() != seq + 1) throw new IllegalArgumentException("journal gap");
            next.merge("EUR/USD",event.delta(),Math::addExact);
            seq = event.seq();
        }
        return new Snapshot(seq,next);
    }

    public static void publish(Path destination,Snapshot value) throws IOException {
        var scratch = Files.createTempFile(destination.toAbsolutePath().getParent(),".snapshot-",".tmp");
        try {
            try (var out = new DataOutputStream(Files.newOutputStream(scratch))) {
                out.writeLong(value.seq());
                out.writeInt(value.values().size());
                for (var entry : new TreeMap<>(value.values()).entrySet()) {
                    out.writeUTF(entry.getKey());
                    out.writeLong(entry.getValue());
                }
            }
            try (var channel = FileChannel.open(scratch,StandardOpenOption.WRITE)) { channel.force(true); }
            Files.move(scratch,destination,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(scratch); }
    }

    public static Snapshot load(Path source) throws IOException {
        try (var in = new DataInputStream(Files.newInputStream(source))) {
            long seq = in.readLong();
            int count = in.readInt();
            if (seq < 0 || count < 0 || count > 10_000) throw new IOException("invalid snapshot header");
            var values = new HashMap<String,Long>();
            for (int i=0;i<count;i++) {
                if (values.put(in.readUTF(),in.readLong()) != null) throw new IOException("repeated key");
            }
            if (in.read() != -1) throw new IOException("extra bytes");
            return new Snapshot(seq,values);
        }
    }
}
