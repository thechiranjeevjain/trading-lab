package org.tradinglab.storage;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.security.*;
import java.util.*;

public final class ChunkStore {
    private ChunkStore() {}
    private static final int VERSION = 1;
    private static final int MAX_ENTRIES = 100_000;
    private static final int HEADER_BYTES = 16;
    private static final int ENTRY_BYTES = 36;
    private static final int DIGEST_BYTES = 32;
    public record Chunk(String sha256,int length) {}
    public record Manifest(List<Chunk> chunks,long bytes) {
        public Manifest { chunks = List.copyOf(chunks); }
    }
    public static Manifest backup(Path input,Path store,int chunkSize) throws IOException {
        if (chunkSize <= 0 || chunkSize > 4*1024*1024) throw new IllegalArgumentException();
        Files.createDirectories(store);
        var chunks = new ArrayList<Chunk>();
        long total = 0;
        try (var in = Files.newInputStream(input)) {
            byte[] block;
            while ((block = in.readNBytes(chunkSize)).length > 0) {
                var chunk = new Chunk(digest(block),block.length);
                var dest = store.resolve(chunk.sha256());
                if (Files.notExists(dest,LinkOption.NOFOLLOW_LINKS)) {
                    var temp = Files.createTempFile(store,".chunk-",".tmp");
                    try {
                        Files.write(temp,block);
                        Files.move(temp,dest,StandardCopyOption.ATOMIC_MOVE);
                    } finally { Files.deleteIfExists(temp); }
                } else verify(store,chunk);
                chunks.add(chunk);
                total = Math.addExact(total,block.length);
            }
        }
        return new Manifest(chunks,total);
    }

    public static byte[] verify(Path store,Chunk chunk) throws IOException {
        if (chunk.sha256() == null || !chunk.sha256().matches("[0-9a-f]{64}")
                || chunk.length() <= 0 || chunk.length() > 4*1024*1024) throw new IOException("invalid manifest entry");
        var path = store.resolve(chunk.sha256());
        try (var source = Files.newInputStream(path,LinkOption.NOFOLLOW_LINKS)) {
            byte[] data = source.readNBytes(chunk.length()+1);
            if (data.length != chunk.length() || !digest(data).equals(chunk.sha256())) throw new IOException("corrupt chunk");
            return data;
        }
    }

    public static String digest(byte[] data) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)); }
        catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }

    public static void publishManifest(Path target,Manifest manifest) throws IOException {
        if (manifest.chunks().size() > MAX_ENTRIES) throw new IOException("too many entries");
        var buffer = new ByteArrayOutputStream();
        try (var body = new DataOutputStream(buffer)) {
            body.writeInt(VERSION);
            body.writeLong(manifest.bytes());
            body.writeInt(manifest.chunks().size());
            long total = 0;
            for (Chunk chunk : manifest.chunks()) {
                if (chunk.sha256() == null || !chunk.sha256().matches("[a-f0-9]{64}")
                        || !validLength(chunk.length())) throw new IOException("bad entry");
                body.write(HexFormat.of().parseHex(chunk.sha256()));
                body.writeInt(chunk.length());
                total += chunk.length();
            }
            if (total != manifest.bytes()) throw new IOException("bad manifest length");
        }
        byte[] payload = buffer.toByteArray();
        var temporary = Files.createTempFile(target.toAbsolutePath().getParent(),".manifest-",".tmp");
        try {
            try (var stream = Files.newOutputStream(temporary)) {
                stream.write(payload);
                stream.write(HexFormat.of().parseHex(digest(payload)));
            }
            try (var file = FileChannel.open(temporary,StandardOpenOption.WRITE)) { file.force(true); }
            Files.move(temporary,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temporary); }
    }

    public static Manifest loadManifest(Path source) throws IOException {
        int maxBytes = HEADER_BYTES + ENTRY_BYTES * MAX_ENTRIES + DIGEST_BYTES;
        byte[] encoded;
        try (var file = Files.newInputStream(source,LinkOption.NOFOLLOW_LINKS)) {
            encoded = file.readNBytes(maxBytes + 1);
        }
        if (encoded.length < HEADER_BYTES + DIGEST_BYTES || encoded.length > maxBytes) throw new IOException("invalid manifest size");
        int bodySize = encoded.length - DIGEST_BYTES;
        byte[] payload = Arrays.copyOf(encoded,bodySize);
        var storedDigest = Arrays.copyOfRange(encoded,bodySize,encoded.length);
        if (!MessageDigest.isEqual(storedDigest,HexFormat.of().parseHex(digest(payload)))) throw new IOException("bad manifest digest");
        try (var body = new DataInputStream(new ByteArrayInputStream(payload))) {
            int version = body.readInt();
            long bytes = body.readLong();
            int count = body.readInt();
            if (version != VERSION || count < 0 || count > MAX_ENTRIES || bodySize != HEADER_BYTES + count * ENTRY_BYTES) {
                throw new IOException("invalid manifest header");
            }
            var chunks = new ArrayList<Chunk>(count);
            long total = 0;
            for (int index=0;index<count;index++) {
                String sha = HexFormat.of().formatHex(body.readNBytes(DIGEST_BYTES));
                int length = body.readInt();
                if (!validLength(length)) throw new IOException("bad chunk length");
                chunks.add(new Chunk(sha,length));
                total += length;
            }
            if (total != bytes) throw new IOException("bad manifest length");
            return new Manifest(chunks,bytes);
        }
    }

    private static boolean validLength(int length) {
        return length > 0 && length <= 4 * 1024 * 1024;
    }
}
