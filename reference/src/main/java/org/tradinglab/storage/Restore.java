package org.tradinglab.storage;

import java.io.*;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import org.tradinglab.storage.ChunkStore.*;

public final class Restore {
    private Restore() {}

    public static void restore(Path store,Manifest manifest,Path output) throws IOException {
        if (manifest.bytes() < 0) throw new IOException("invalid total bytes");
        var storePath = store.toRealPath();
        var outputParent = output.toAbsolutePath().getParent().toRealPath();
        if (outputParent.startsWith(storePath)) throw new IOException("cannot publish into chunk store");
        var scratch = Files.createTempFile(outputParent,".restore-",".tmp");
        try {
            long total = 0;
            try (var destination = Files.newOutputStream(scratch)) {
                for (Chunk chunk : manifest.chunks()) {
                    var data = ChunkStore.verify(store,chunk);
                    if (data.length > manifest.bytes() - total) throw new IOException("manifest length mismatch");
                    destination.write(data);
                    total += data.length;
                }
            }
            if (total != manifest.bytes()) throw new IOException("manifest length mismatch");
            try (var channel = FileChannel.open(scratch,StandardOpenOption.WRITE)) { channel.force(true); }
            Files.move(scratch,output,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(scratch); }
    }
}
