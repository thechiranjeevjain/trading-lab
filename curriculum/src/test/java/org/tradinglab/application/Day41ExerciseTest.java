package org.tradinglab.application;

import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import org.tradinglab.connectivity.DurableOrderGateway;
import org.tradinglab.exchange.DurableOrderFlow;
import org.tradinglab.exchange.DurableOrderFlow.Balances;
import org.tradinglab.exchange.DurableOrderFlow.Command;
import org.tradinglab.exchange.DurableOrderFlow.Receipt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.application.Capstone.*;

@Timeout(40)
class Day41ExerciseTest {
    private static final Receipt RECEIPT = new Receipt(1, 7, 110_004, 5);
    private static final Balances EMPTY = new Balances(0, 0, 2_000_000, 0, 0, 20);
    private static final Balances SETTLED = new Balances(1, 1, 1_449_980, 5, 550_020, 15);

    @Test void restoresHedgedNetInventoryFromAByteIdenticalJournal(@TempDir Path dir) throws Exception {
        assertEquals(new Report(1,110005,10,0,2),run(dir));
        assertEquals(-1,Files.mismatch(dir.resolve("orders.wal"),dir.resolve("restored.wal")));
        assertThrows(IOException.class,() -> run(dir));
    }

    @Test void orderFlowReservesAtTheLimitAndSettlesOnceAtTheRestingPrice(@TempDir Path dir) throws Exception {
        try (var flow = DurableOrderFlow.open(dir)) {
            var tooExpensive = assertThrows(ExecutionException.class,
                    () -> flow.submit(new Command(8, 500_000, 5)).get(5, TimeUnit.SECONDS));
            assertInstanceOf(IllegalArgumentException.class, tooExpensive.getCause());
            assertEquals(EMPTY, flow.balances().get(5, TimeUnit.SECONDS));

            var order = new Command(7, 110_010, 5);
            var first = flow.submit(order);
            var duplicate = flow.submit(order);
            assertEquals(RECEIPT, first.get(5, TimeUnit.SECONDS));
            assertEquals(RECEIPT, duplicate.get(5, TimeUnit.SECONDS));
            var conflict = assertThrows(ExecutionException.class,
                    () -> flow.submit(new Command(7, 110_010, 6)).get(5, TimeUnit.SECONDS));
            assertInstanceOf(IllegalArgumentException.class, conflict.getCause());
            assertEquals(SETTLED, flow.balances().get(5, TimeUnit.SECONDS));
        }
    }

    @Test void orderFlowProcessDeathAfterCommitAndBeforeAckProducesOneFillAndOneSettlement(@TempDir Path dir)
            throws Exception {
        Path exchange = Files.createDirectory(dir.resolve("exchange"));
        try (var empty = DurableOrderFlow.open(exchange)) {
            assertEquals(EMPTY, empty.balances().get(5, TimeUnit.SECONDS));
        }

        String ticket;
        try (var primary = Gateway.start(exchange, dir.resolve("primary.log"), true);
             var buyer = primary.connect()) {
            Gateway.send(buyer, "ORDER 7 110010 5");
            ticket = primary.awaitLine("COMMITTED ").substring("COMMITTED ".length());
            assertEquals("RECEIPT 1 7 110004 5", ticket);
            primary.kill();
            assertDisconnectedWithoutResponse(buyer);
        }
        Path journal = exchange.resolve(DurableOrderFlow.JOURNAL);
        byte[] committed = readStoppedJournal(journal);
        assertTrue(committed.length > 0);
        try (var restarted = Gateway.start(exchange, dir.resolve("restarted.log"), false)) {
            String expectedState = "STATE 1 1 1449980 5 550020 15";
            assertEquals(expectedState, restarted.request("STATE"));
            assertEquals(ticket, restarted.request("ORDER 7 110010 5"));
            assertEquals("REJECT command ID conflict", restarted.request("ORDER 7 110010 6"));
            assertEquals(expectedState, restarted.request("STATE"));
        }
        assertArrayEquals(committed, readStoppedJournal(journal));
    }

    @Test void orderFlowRepairsAShortTailAndRejectsACorruptCompleteRecord(@TempDir Path dir) throws Exception {
        try (var flow = DurableOrderFlow.open(dir)) {
            assertEquals(RECEIPT, flow.submit(new Command(7, 110_010, 5)).get(5, TimeUnit.SECONDS));
        }
        Path journal = dir.resolve(DurableOrderFlow.JOURNAL);
        byte[] complete = Files.readAllBytes(journal);
        Files.write(journal, new byte[] {1, 2, 3}, StandardOpenOption.APPEND);
        try (var reopened = DurableOrderFlow.open(dir)) {
            assertEquals(RECEIPT, reopened.submit(new Command(7, 110_010, 5)).get(5, TimeUnit.SECONDS));
            assertEquals(SETTLED, reopened.balances().get(5, TimeUnit.SECONDS));
        }
        assertArrayEquals(complete, Files.readAllBytes(journal));
        complete[complete.length - 1] ^= 1;
        Files.write(journal, complete);
        assertThrows(IOException.class, () -> {
            try (var ignored = DurableOrderFlow.open(dir)) {
                fail("corrupt order journal opened");
            }
        });
        assertArrayEquals(complete, Files.readAllBytes(journal));
    }

    private static byte[] readStoppedJournal(Path journal) throws IOException, InterruptedException {
        // Windows can release the terminated process's byte-range lock after waitFor returns.
        long started = System.nanoTime();
        while (true) {
            try {
                return Files.readAllBytes(journal);
            } catch (IOException unavailable) {
                if (System.nanoTime() - started >= TimeUnit.SECONDS.toNanos(5)) throw unavailable;
                Thread.sleep(20);
            }
        }
    }

    private static void assertDisconnectedWithoutResponse(Socket client) throws IOException {
        try {
            assertEquals(-1, client.getInputStream().read(), "gateway sent a response before the crash");
        } catch (SocketException reset) {
            // The OS may send a reset instead of EOF when it kills the peer.
        }
    }

    private record Gateway(Process process, Path output) implements AutoCloseable {
        static Gateway start(Path exchange, Path output, boolean hold) throws Exception {
            var executable = Path.of(System.getProperty("java.home"), "bin", "java");
            var classes = Path.of(DurableOrderGateway.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            var builder = new ProcessBuilder(executable.toString(), "-cp", classes.toString(),
                    DurableOrderGateway.class.getName(), exchange.toString());
            if (hold) builder.command().add("--hold-after-commit");
            return new Gateway(builder.redirectErrorStream(true).redirectOutput(output.toFile()).start(), output);
        }

        Socket connect() throws Exception {
            int port = Integer.parseInt(awaitLine("READY ").substring("READY ".length()));
            var socket = new Socket("127.0.0.1", port);
            socket.setSoTimeout(5_000);
            return socket;
        }

        String request(String text) throws Exception {
            try (var socket = connect()) {
                send(socket, text);
                return new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII))
                        .readLine();
            }
        }

        static void send(Socket socket, String text) throws IOException {
            socket.getOutputStream().write((text + "\n").getBytes(StandardCharsets.US_ASCII));
        }

        String awaitLine(String prefix) throws Exception {
            long started = System.nanoTime();
            while (System.nanoTime() - started < TimeUnit.SECONDS.toNanos(10)) {
                for (var line : Files.readAllLines(output)) {
                    if (line.startsWith(prefix)) return line;
                }
                if (!process.isAlive()) break;
                Thread.sleep(10);
            }
            throw new AssertionError("Gateway did not report " + prefix + " in " + Files.readString(output));
        }

        void kill() throws InterruptedException {
            process.destroyForcibly();
            assertTrue(process.waitFor(5, TimeUnit.SECONDS), "gateway child did not stop");
        }

        @Override
        public void close() throws InterruptedException {
            if (process.isAlive()) kill();
        }
    }
}
