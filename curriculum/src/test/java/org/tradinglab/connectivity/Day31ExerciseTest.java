package org.tradinglab.connectivity;

import java.io.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.connectivity.LineProtocol.*;

@Timeout(10)
class Day31ExerciseTest {
    @Test void handlesFrameBoundaryAndBadEof() throws Exception {
        var input = new ByteArrayInputStream("ABC\nDEF\n".getBytes(StandardCharsets.US_ASCII));
        assertEquals("ABC",read(input,3));
        assertEquals("DEF",read(input,3));
        assertThrows(EOFException.class,() -> read(new ByteArrayInputStream(new byte[]{65}),3));
        assertThrows(IOException.class,() -> read(new ByteArrayInputStream(new byte[]{65,66,10}),1));
    }
}
