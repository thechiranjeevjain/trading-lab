package org.tradinglab.benchmarks;

import java.nio.ByteBuffer;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.tradinglab.connectivity.ItchAddFields;

@State(Scope.Thread)
public class ItchDecodeBenchmark {
    private static final int FRAMES = 64;
    private final byte[][] inputs = new byte[FRAMES][];
    private final int[] offsets = new int[FRAMES];
    private int cursor;

    @Setup
    public void prepare() {
        for (int i = 0; i < FRAMES; i++) {
            int offset = i % 8;
            byte[] frame = new byte[offset + ItchAddFields.LENGTH];
            ByteBuffer.wrap(frame).put(offset, (byte) 'A').putLong(offset + 11, 10L + i)
                    .put(offset + 19, (byte) (i % 2 == 0 ? 'B' : 'S'))
                    .putInt(offset + 20, 100 + i).putInt(offset + 32, 2_500_000 + i);
            inputs[i] = frame;
            offsets[i] = offset;
        }
    }

    @Benchmark
    public ItchAddFields.Fields copying() {
        int i = cursor++ & (FRAMES - 1);
        return ItchAddFields.copying(inputs[i], offsets[i]);
    }

    @Benchmark
    public ItchAddFields.Fields direct() {
        int i = cursor++ & (FRAMES - 1);
        return ItchAddFields.direct(inputs[i], offsets[i]);
    }
}
