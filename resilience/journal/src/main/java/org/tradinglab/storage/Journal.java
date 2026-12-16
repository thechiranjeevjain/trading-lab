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
    public static Replay read(Path file) throws IOException { throw new UnsupportedOperationException("Day 18"); }
    public static void append(Path file,Event event) throws IOException { throw new UnsupportedOperationException("Day 18"); }
}
