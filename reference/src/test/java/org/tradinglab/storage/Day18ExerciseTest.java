package org.tradinglab.storage;

import java.io.*;
import java.nio.*;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32C;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.storage.Journal.*;

@Timeout(10)
class Day18ExerciseTest {
    @Test void recoversIncompleteTailAndRejectsSequenceGaps(@TempDir Path dir) throws Exception {
        var file = dir.resolve("events");
        append(file,new Event(1,-5));
        Files.write(file,new byte[]{1,2,3},StandardOpenOption.APPEND);
        assertEquals(new Replay(List.of(new Event(1,-5)),FRAME,true),read(file));
        assertThrows(IllegalArgumentException.class,() -> append(file,new Event(3,10)));
        append(file,new Event(2,5));
        assertEquals(new Replay(List.of(new Event(1,-5),new Event(2,5)),2L*FRAME,false),read(file));
    }

    @Test void fullCorruptFrameFailsClosed(@TempDir Path dir) throws Exception {
        var file = dir.resolve("events");
        append(file,new Event(1,8));
        byte[] frame = Files.readAllBytes(file);
        frame[15] ^= 1;
        Files.write(file,frame);
        assertThrows(IOException.class,() -> read(file));
        assertThrows(IOException.class,() -> append(file,new Event(2,1)));
        assertArrayEquals(frame,Files.readAllBytes(file));
    }
}
