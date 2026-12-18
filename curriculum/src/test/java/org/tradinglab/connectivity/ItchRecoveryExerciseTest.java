package org.tradinglab.connectivity;

import java.nio.ByteBuffer;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.connectivity.ItchRecovery.Result.*;

class ItchRecoveryExerciseTest {
    @Test
    void gapFreezesTheBookUntilMissingAndLaterFramesAreReplayed() {
        ItchRecovery feed = new ItchRecovery(7);
        assertEquals(APPLIED, feed.accept(1, add(10, 100)));
        assertEquals(GAP, feed.accept(3, execute(10, 30)));
        assertTrue(feed.isStale());
        assertEquals(1, feed.view().sequence());
        assertEquals(100, feed.view().book().get(10L).remaining());

        assertEquals(APPLIED, feed.accept(2, add(20, 200)));
        assertTrue(feed.isStale());
        assertEquals(APPLIED, feed.accept(3, execute(10, 30)));
        assertFalse(feed.isStale());
        assertEquals(DUPLICATE, feed.accept(3, execute(10, 30)));
        assertEquals(70, feed.view().book().get(10L).remaining());
        assertEquals(APPLIED, feed.accept(4, payload('D', 19, 20).array()));
        assertEquals(1, feed.view().book().size());
    }

    @Test
    void rejectsOldSnapshotAndReplaysOnlyAfterTheInstalledWatermark() {
        ItchRecovery feed = new ItchRecovery(7);
        feed.accept(1, add(10, 100));
        feed.accept(5, execute(10, 30));
        assertFalse(feed.install(new ItchRecovery.Snapshot(4, Map.of())));
        assertEquals(1, feed.view().sequence());
        assertTrue(feed.isStale());

        var restored = new ItchRecovery.Snapshot(5, Map.of(40L, new ItchRecovery.Order((byte) 'S', 70, 5)));
        assertTrue(feed.install(restored));
        assertEquals(restored, feed.view());
        assertFalse(feed.isStale());
        assertEquals(DUPLICATE, feed.accept(5, execute(40, 30)));
        assertEquals(APPLIED, feed.accept(6, execute(40, 30)));
        assertEquals(40, feed.view().book().get(40L).remaining());
    }

    @Test
    void invalidExpectedFrameCannotAdvanceOrPartiallyMutateBook() {
        ItchRecovery feed = new ItchRecovery(7);
        feed.accept(1, add(10, 5));
        var before = feed.view();
        assertEquals(INVALID, feed.accept(2, new byte[]{'E'}));
        assertEquals(INVALID, feed.accept(2, execute(10, 6)));
        assertEquals(INVALID, feed.accept(2, add(10, 700)));
        assertEquals(INVALID, feed.accept(2, payload('D', 19, 10).putShort(1, (short) 8).array()));
        assertEquals(before, feed.view());
        assertTrue(feed.isStale());
        assertEquals(APPLIED, feed.accept(2, execute(10, 5)));
        assertTrue(feed.view().book().isEmpty());
        assertFalse(feed.isStale());
    }

    private static byte[] add(long reference, int shares) {
        return payload('A', 36, reference).put(19, (byte) 'B').putInt(20, shares).putInt(32, 500).array();
    }

    private static byte[] execute(long reference, int shares) {
        return payload('E', 31, reference).putInt(19, shares).array();
    }

    private static ByteBuffer payload(char type, int length, long reference) {
        return ByteBuffer.allocate(length).put(0, (byte) type).putShort(1, (short) 7).putLong(11, reference);
    }
}
