package org.tradinglab.adapter.spring;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LocalApplicationTest {
    @LocalServerPort int port;

    @Test void testsHttpInvalidRetryAndConflictOnRealLoopback() throws Exception {
        try (var client = HttpClient.newHttpClient()) {
            assertEquals(200,get(client,"/health").statusCode());
            assertEquals(404,get(client,"/triage/local-model").statusCode());
            String one = "{\"id\":\"test-order\",\"symbol\":\"EUR/USD\",\"side\":\"BUY\",\"ticks\":100,\"units\":1}";
            String changed = one.replace("\"units\":1","\"units\":2");
            assertEquals(400,post(client,null,one).statusCode());
            assertEquals(400,post(client,"bad",one.replace("\"units\":1","\"units\":0")).statusCode());
            var accepted = post(client,"retry-id",one);
            assertEquals(202,accepted.statusCode());
            assertEquals(accepted.body(),post(client,"retry-id",one).body());
            assertEquals(409,post(client,"retry-id",changed).statusCode());
            assertTrue(get(client,"/triage").body().contains("BACKPRESSURE"));
            var quote = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/quotes"))
                    .header("Content-Type","application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{\"client\":\"lab\",\"side\":\"BUY\",\"units\":10}"))
                    .build(),HttpResponse.BodyHandlers.ofString());
            assertEquals(200,quote.statusCode());
            assertTrue(quote.body().contains("\"ticks\":110005"));
        }
    }

    private HttpResponse<String> get(HttpClient client,String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(HttpClient client,String key,String json) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/orders"))
                .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(json));
        if (key != null) request.header("Idempotency-Key",key);
        return client.send(request.build(),HttpResponse.BodyHandlers.ofString());
    }
}
