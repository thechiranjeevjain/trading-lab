package org.tradinglab.storage;

import java.io.*;
import java.nio.*;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.storage.PositionalCopy.*;

@Timeout(10)
class Day20ExerciseTest {
    @Test void copiesOddLastChunkAndEmptyFile(@TempDir Path dir) throws Exception {
        var source = dir.resolve("data");
        var target = dir.resolve("copy");
        byte[] data = new byte[1031];
        new Random(42).nextBytes(data);
        Files.write(source,data);
        assertEquals(data.length,copy(source,target,63,4));
        assertArrayEquals(data,Files.readAllBytes(target));
        assertThrows(IllegalArgumentException.class,() -> copy(source,source,63,2));
        Files.write(source,new byte[0]);
        assertEquals(0,copy(source,target,63,2));
        assertEquals(0,Files.size(target));
    }

    @Test void unexpectedEofFailsRatherThanPadding(@TempDir Path dir) throws Exception {
        try (var input = FileChannel.open(Files.write(dir.resolve("in"),new byte[1]));
             var output = FileChannel.open(dir.resolve("out"),StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)) {
            assertThrows(EOFException.class,() -> transfer(input,output,0,2,ByteBuffer.allocate(2)));
        }
    }
}
