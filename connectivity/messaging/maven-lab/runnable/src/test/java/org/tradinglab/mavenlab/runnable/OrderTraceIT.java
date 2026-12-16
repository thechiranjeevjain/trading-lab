package org.tradinglab.mavenlab.runnable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.SocketTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(40)
class OrderTraceIT {
    private static final Pattern READY = Pattern.compile("READY port=(\\d{1,5}) pid=\\d+");

    @Test
    void approvesInlineAndSendsTheSameOrderToAnotherJvm(@TempDir Path directory) throws Exception {
        try (var consumer = Child.start("consumerJar", directory.resolve("consumer.log"))) {
            int port = consumer.port();
            try (var orderApp = Child.start("producerJar", directory.resolve("producer.log"),
                    Integer.toString(port), "lab-7", "5")) {
                String exchangeTrace = orderApp.successfulOutput();
                String consumerTrace = consumer.successfulOutput();
                String producerPid = " pid=" + orderApp.process().pid();
                var stages = exchangeTrace.lines().toList();
                assertEquals(List.of(
                        "SUBMIT id=lab-7" + producerPid + " thread=main",
                        "SYNC_RISK id=lab-7" + producerPid + " thread=main approved=true",
                        "ASYNC_SEND id=lab-7" + producerPid + " thread=event-publisher",
                        "RESULT id=lab-7 status=ACCEPTED"
                ), stages);
                assertNotEquals(orderApp.process().pid(), consumer.process().pid());
                assertEquals(List.of(
                        "READY port=" + port + " pid=" + consumer.process().pid(),
                        "CONSUME id=lab-7 units=5 pid=" + consumer.process().pid()
                ), consumerTrace.lines().toList());
                System.out.print(exchangeTrace);
                System.out.print(consumerTrace);
            }
        }
    }

    @Test
    void rejectsAtTheSynchronousGateWithoutOpeningTheAsyncConnection(@TempDir Path directory) throws Exception {
        try (var peer = new ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"));
             var orderApp = Child.start("producerJar", directory.resolve("rejected.log"),
                     Integer.toString(peer.getLocalPort()), "lab-8", "11")) {
            String trace = orderApp.successfulOutput();
            String producerPid = " pid=" + orderApp.process().pid();
            assertEquals(List.of(
                    "SUBMIT id=lab-8" + producerPid + " thread=main",
                    "SYNC_RISK id=lab-8" + producerPid + " thread=main approved=false",
                    "RESULT id=lab-8 status=REJECTED"
            ), trace.lines().toList());
            peer.setSoTimeout(200);
            assertThrows(SocketTimeoutException.class, () -> {
                try (var unexpected = peer.accept()) {
                    fail("Rejected order reached the async peer");
                }
            });
            System.out.print(trace);
        }
    }

    private record Child(Process process, Path log) implements AutoCloseable {
        static Child start(String artifactProperty, Path log, String... arguments) throws Exception {
            Path jar = Path.of(System.getProperty(artifactProperty));
            assertTrue(Files.isRegularFile(jar), () -> "Build the runnable JAR first: " + jar);
            Path java = Path.of(System.getProperty("java.home"), "bin", "java");
            var command = new ArrayList<>(List.of(java.toString(), "-jar", jar.toString()));
            command.addAll(List.of(arguments));
            var process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start();
            return new Child(process, log);
        }

        int port() throws Exception {
            long start = System.nanoTime();
            while (System.nanoTime() - start < TimeUnit.SECONDS.toNanos(10)) {
                for (String line : Files.readAllLines(log)) {
                    var ready = READY.matcher(line);
                    if (ready.matches()) return Integer.parseInt(ready.group(1));
                }
                if (!process.isAlive()) break;
                Thread.sleep(10);
            }
            throw new AssertionError("Consumer did not become ready:\n" + Files.readString(log));
        }

        String successfulOutput() throws Exception {
            assertTrue(process.waitFor(10, TimeUnit.SECONDS), "Child process did not finish");
            String trace = Files.readString(log);
            assertEquals(0, process.exitValue(), trace);
            return trace;
        }

        @Override
        public void close() throws InterruptedException {
            if (process.isAlive()) {
                process.destroyForcibly();
                assertTrue(process.waitFor(5, TimeUnit.SECONDS), "Child process did not stop");
            }
        }
    }
}
