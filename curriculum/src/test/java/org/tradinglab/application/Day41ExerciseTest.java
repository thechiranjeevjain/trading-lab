package org.tradinglab.application;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.tradinglab.bank.*;
import org.tradinglab.common.Market.*;
import org.tradinglab.exchange.*;
import org.tradinglab.storage.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.application.Capstone.*;

@Timeout(10)
class Day41ExerciseTest {
    @Test void restoresHedgedNetInventoryFromAByteIdenticalJournal(@TempDir Path dir) throws Exception {
        assertEquals(new Report(1,110005,10,0,2),run(dir));
        assertEquals(-1,Files.mismatch(dir.resolve("orders.wal"),dir.resolve("restored.wal")));
        assertThrows(IOException.class,() -> run(dir));
    }
}
