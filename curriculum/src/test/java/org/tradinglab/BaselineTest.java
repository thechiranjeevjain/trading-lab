package org.tradinglab;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.net.*;
import java.net.http.*;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class BaselineTest {
    @Test void fixedSeedAndPositiveUncrossedTicks() {
        long[] a = Baseline.syntheticTicks(42);
        assertArrayEquals(a,Baseline.syntheticTicks(42));
        assertTrue(a[0] > 0 && a[1] > a[0]);
    }

    @Test void persistsBootCountAcrossCalls(@TempDir Path temp) throws Exception {
        assertEquals(1,Baseline.recordBoot(temp.toString()));
        assertEquals(2,Baseline.recordBoot(temp.toString()));
    }

    @Test void servesOnlyTheExpectedReadPath() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),1);
        Baseline.get(server,"/live","text/plain","alive\n");
        server.start();
        try (var client = HttpClient.newHttpClient()) {
            var url = "http://127.0.0.1:" + server.getAddress().getPort() + "/live";
            var response = client.send(HttpRequest.newBuilder(URI.create(url)).GET().build(),HttpResponse.BodyHandlers.ofString());
            assertEquals(200,response.statusCode());
            assertEquals("alive\n",response.body());
            assertEquals(405,client.send(HttpRequest.newBuilder(URI.create(url)).POST(HttpRequest.BodyPublishers.noBody())
                    .build(),HttpResponse.BodyHandlers.discarding()).statusCode());
            assertEquals(404,client.send(HttpRequest.newBuilder(URI.create(url+"/extra")).GET()
                    .build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        } finally { server.stop(0); }
    }
}
