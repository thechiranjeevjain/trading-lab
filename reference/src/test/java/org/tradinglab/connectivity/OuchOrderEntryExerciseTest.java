package org.tradinglab.connectivity;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.connectivity.OuchOrderEntry.Status.*;

class OuchOrderEntryExerciseTest {
    @Test
    void loopbackEnterAndCancelRetriesHaveOneEffectEach() throws Exception {
        var gateway = new OuchOrderEntry(1_000);
        try (var server = OuchOrderEntry.listen()) {
            byte[] first = enter(7, 4, 100);
            assertEquals("ACCEPTED", send(gateway, server, first, first.length));
            assertEquals("ACCEPTED", send(gateway, server, first, first.length));
            assertEquals("CONFLICT", send(gateway, server, enter(7, 5, 100), 47));
            assertEquals(1, gateway.openOrders());
            assertEquals(400, gateway.reserved());
            assertEquals("CANCELLED", send(gateway, server, cancel(7), 9));
            assertEquals("CANCELLED", send(gateway, server, cancel(7), 9));
            assertEquals("ACCEPTED", send(gateway, server, first, 47));
            assertEquals(0, gateway.openOrders());
            assertEquals(0, gateway.reserved());
        }
    }

    @Test
    void enforcesLimitBeforeMultiplicationAndRetainsTheDecision() {
        var gateway = new OuchOrderEntry(1_000);
        assertEquals(ACCEPTED, gateway.accept(enter(10, 4, 100)));
        byte[] overLimit = enter(11, 4, 200);
        assertEquals(LIMIT, gateway.accept(overLimit));
        assertEquals(LIMIT, gateway.accept(enter(12, 4, Long.MAX_VALUE)));
        assertEquals(OUT_OF_ORDER, gateway.accept(enter(9, 1, 10)));
        assertEquals(400, gateway.reserved());
        assertEquals(CANCELLED, gateway.accept(cancel(10)));
        assertEquals(LIMIT, gateway.accept(overLimit));
        assertEquals(UNKNOWN_ORDER, gateway.accept(cancel(11)));
        assertEquals(ACCEPTED, gateway.accept(enter(13, 4, 200)));
        assertEquals(800, gateway.reserved());
    }

    @Test
    void rejectsUnsupportedOrTruncatedFramesBeforeStateMutation() throws Exception {
        var gateway = new OuchOrderEntry(1_000);
        assertEquals(MALFORMED, gateway.accept(ByteBuffer.wrap(cancel(7)).putInt(5, 10).array()));
        assertEquals(MALFORMED, gateway.accept(ByteBuffer.wrap(enter(7, 4, 100)).putShort(45, (short) 1).array()));
        try (var server = OuchOrderEntry.listen()) {
            assertEquals("MALFORMED", send(gateway, server, new byte[]{'O'}, 47));
            assertEquals("MALFORMED", send(gateway, server, new byte[]{'O'}, 65_535));
        }
        assertEquals(0, gateway.openOrders());
        assertEquals(0, gateway.reserved());
    }

    private static byte[] enter(int reference, int quantity, long price) {
        return ByteBuffer.allocate(47).put((byte) 'O').putInt(reference).put((byte) 'B').putInt(quantity)
                .put("LAB     ".getBytes(StandardCharsets.US_ASCII)).putLong(price)
                .put("0YPNN".getBytes(StandardCharsets.US_ASCII))
                .put("LABORDER      ".getBytes(StandardCharsets.US_ASCII)).putShort((short) 0).array();
    }

    private static byte[] cancel(int reference) {
        return ByteBuffer.allocate(9).put((byte) 'X').putInt(reference).putInt(0).array();
    }

    private static String send(OuchOrderEntry gateway, ServerSocket server, byte[] bytes, int declaredLength)
            throws Exception {
        try (var executor = Executors.newSingleThreadExecutor();
                var client = new Socket("127.0.0.1", server.getLocalPort())) {
            var served = executor.submit(() -> {
                gateway.serveOne(server);
                return null;
            });
            client.setSoTimeout(5_000);
            var output = new DataOutputStream(client.getOutputStream());
            output.writeShort(declaredLength);
            output.write(bytes);
            client.shutdownOutput();
            var response = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII));
            String status = response.readLine();
            served.get(5, TimeUnit.SECONDS);
            return status;
        }
    }
}
