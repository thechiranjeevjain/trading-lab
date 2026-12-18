package org.tradinglab.connectivity;

import java.nio.ByteBuffer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItchDecodeExerciseTest {
    @Test
    void bothPathsReadIdenticalUnsignedFieldsAtDifferentOffsets() {
        for (int offset = 0; offset < 8; offset++) {
            byte[] frame = ByteBuffer.allocate(36 + offset)
                    .put(offset, (byte) 'A').putLong(offset + 11, 0x8123_4567_89ab_cdefL)
                    .put(offset + 19, (byte) 'S').putInt(offset + 20, -1).putInt(offset + 32, 0xee00_0000)
                    .array();
            var expected = new ItchAddFields.Fields(0x8123_4567_89ab_cdefL, (byte) 'S',
                    0xffff_ffffL, 0xee00_0000L);
            assertEquals(expected, ItchAddFields.copying(frame, offset));
            assertEquals(expected, ItchAddFields.direct(frame, offset));
        }
    }

    @Test
    void bothPathsRejectWrongTypeAndOutOfBoundsOffsets() {
        byte[] wrongType = new byte[36];
        byte[] valid = new byte[36];
        valid[0] = 'A';
        for (int offset : new int[]{-1, 1, Integer.MAX_VALUE}) {
            assertThrows(IllegalArgumentException.class, () -> ItchAddFields.direct(valid, offset));
            assertThrows(IllegalArgumentException.class, () -> ItchAddFields.copying(valid, offset));
        }
        assertThrows(IllegalArgumentException.class, () -> ItchAddFields.direct(wrongType, 0));
        assertThrows(IllegalArgumentException.class, () -> ItchAddFields.copying(wrongType, 0));
    }
}
