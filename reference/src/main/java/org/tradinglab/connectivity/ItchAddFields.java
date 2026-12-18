package org.tradinglab.connectivity;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/** Selected fields of a 36-byte TotalView-ITCH 5.0 Add Order (A) payload. */
public final class ItchAddFields {
    public static final int LENGTH = 36;

    private static final VarHandle LONG = MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.BIG_ENDIAN);
    private static final VarHandle INT = MethodHandles.byteArrayViewVarHandle(int[].class, ByteOrder.BIG_ENDIAN);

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
        return new Fields((long) LONG.get(input, offset + 11), input[offset + 19],
                Integer.toUnsignedLong((int) INT.get(input, offset + 20)),
                Integer.toUnsignedLong((int) INT.get(input, offset + 32)));
    }

    private static void requireAdd(byte[] input, int offset) {
        if (offset < 0 || offset > input.length - LENGTH || input[offset] != 'A') {
            throw new IllegalArgumentException("Expected a complete ITCH A payload");
        }
    }
}
