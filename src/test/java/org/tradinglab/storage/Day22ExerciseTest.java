package org.tradinglab.storage;

import java.io.*;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import org.tradinglab.storage.ChunkStore.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.storage.Restore.*;

@Timeout(10)
class Day22ExerciseTest {
    @Test void checksumFailureLeavesPriorOutputUntouched(@TempDir Path dir) throws Exception {
        var bytes = new byte[]{1,2,3};
        var file = Files.write(dir.resolve("source"),bytes);
        var store = dir.resolve("chunks");
        var manifest = ChunkStore.backup(file,store,2);
        var output = dir.resolve("restored");
        restore(store,manifest,output);
        assertArrayEquals(bytes,Files.readAllBytes(output));
        var chunk = manifest.chunks().getLast();
        Files.write(store.resolve(chunk.sha256()),new byte[]{0});
        assertThrows(IOException.class,() -> restore(store,manifest,output));
        assertArrayEquals(bytes,Files.readAllBytes(output));
        assertThrows(IOException.class,() -> restore(store,manifest,store.resolve("unsafe")));
    }
}
