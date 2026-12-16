package org.tradinglab.storage;

import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;

public final class ChunkStore {
    private ChunkStore() {}
    public record Chunk(String sha256,int length) {}
    public record Manifest(List<Chunk> chunks,long bytes) {
        public Manifest { chunks = List.copyOf(chunks); }
    }
    public static Manifest backup(Path input,Path store,int chunkSize) throws IOException { throw new UnsupportedOperationException("Day 21"); }
    public static byte[] verify(Path store,Chunk chunk) throws IOException { throw new UnsupportedOperationException("Day 21"); }
    public static String digest(byte[] data) { throw new UnsupportedOperationException("Day 21"); }
    public static void publishManifest(Path target,Manifest manifest) throws IOException { throw new UnsupportedOperationException("Day 21"); }
    public static Manifest loadManifest(Path source) throws IOException { throw new UnsupportedOperationException("Day 21"); }
}
