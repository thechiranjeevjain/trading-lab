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
    public static void put(Versioned versions, Snapshot snapshot, int keep) { throw new UnsupportedOperationException("Day 19"); }
    public static Optional<Snapshot> at(Versioned versions,long seq) { throw new UnsupportedOperationException("Day 19"); }
    public static Snapshot replay(Snapshot snapshot,List<Event> events) { throw new UnsupportedOperationException("Day 19"); }
    public static void publish(Path destination,Snapshot value) throws IOException { throw new UnsupportedOperationException("Day 19"); }
    public static Snapshot load(Path source) throws IOException { throw new UnsupportedOperationException("Day 19"); }
}
