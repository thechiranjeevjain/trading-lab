package org.tradinglab.connectivity;

import java.nio.ByteBuffer;
import java.util.Arrays;

/** Selected fields of a 36-byte TotalView-ITCH 5.0 Add Order (A) payload. */
public final class ItchAddFields {
    public static final int LENGTH = 36;

    private ItchAddFields() {}

    public record Fields(long orderReference, byte side, long shares, long priceTicks) {}

    public static Fields copying(byte[] input, int offset) {
        requireAdd(input, offset);
        ByteBuffer frame = ByteBuffer.wrap(Arrays.copyOfRange(input, offset, offset + LENGTH));
        return new Fields(frame.getLong(11), frame.get(19),
                Integer.toUnsignedLong(frame.getInt(20)), Integer.toUnsignedLong(frame.getInt(32)));
    }

    public static Fields direct(byte[] input, int offset) {
        requireAdd(input, offset);
        // TODO Day 17: read the same fields without copying or wrapping the input.
        throw new UnsupportedOperationException("Day 17 direct ITCH decode");
    }

    private static void requireAdd(byte[] input, int offset) {
        if (offset < 0 || offset > input.length - LENGTH || input[offset] != 'A') {
            throw new IllegalArgumentException("Expected a complete ITCH A payload");
        }
    }
}
