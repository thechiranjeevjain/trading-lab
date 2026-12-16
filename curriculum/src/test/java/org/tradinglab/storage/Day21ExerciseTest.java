package org.tradinglab.storage;

import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.storage.ChunkStore.*;

@Timeout(10)
class Day21ExerciseTest {
    @Test void reusesUnchangedChunksAndDetectsCorruption(@TempDir Path dir) throws Exception {
        var input = Files.write(dir.resolve("input"),new byte[]{1,2,1,2,3});
        var store = dir.resolve("chunks");
        var first = backup(input,store,2);
        assertEquals(first,backup(input,store,2));
        assertEquals(first.chunks().get(0),first.chunks().get(1));
        Files.write(input,new byte[]{1,2,1,7,3});
        var changed = backup(input,store,2);
        assertEquals(first.chunks().getFirst(),changed.chunks().getFirst());
        assertNotEquals(first.chunks().get(1),changed.chunks().get(1));
        try (var files = Files.list(store)) { assertEquals(3,files.count()); }
        Files.write(store.resolve(first.chunks().getFirst().sha256()),new byte[]{9,9});
        assertThrows(IOException.class,() -> verify(store,first.chunks().getFirst()));
        assertThrows(IOException.class,() -> verify(store,new Chunk("../input",1)));
    }

    @Test void persistsManifestAndRejectsCorruptCopies(@TempDir Path dir) throws Exception {
        var input = Files.write(dir.resolve("input"),new byte[]{1,2,1,2,3});
        var recorded = backup(input,dir.resolve("chunks"),2);
        var manifest = dir.resolve("manifest");
        publishManifest(manifest,recorded);
        assertEquals(recorded,loadManifest(manifest));
        var broken = Files.readAllBytes(manifest);
        broken[9] ^= 1;
        var corrupt = Files.write(dir.resolve("manifest.copy"),broken);
        assertThrows(IOException.class,() -> loadManifest(corrupt));
        assertEquals(recorded,loadManifest(manifest));
    }
}
