package org.tradinglab.connectivity;

import io.aeron.Aeron;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.tradinglab.connectivity.AeronVenueFixture.CHANNEL;
import static org.tradinglab.connectivity.AeronVenueFixture.REPLIES;
import static org.tradinglab.connectivity.AeronVenueFixture.REQUESTS;
import static org.tradinglab.connectivity.AeronVenueFixture.add;
import static org.tradinglab.connectivity.AeronVenueFixture.await;
import static org.tradinglab.connectivity.AeronVenueFixture.execute;
import static org.tradinglab.connectivity.AeronVenueFixture.order;

class AeronVenueFlowExerciseTest {
    @TempDir Path temp;

    @Test
    void recoversTheFeedAndRetriesAnOrderWhoseFirstReplyCouldNotBePublished() throws Exception {
        var feed = new ItchRecovery(7);
        var orders = new OuchOrderEntry(1_000);
        try (var driver = AeronVenueFixture.launch(temp.resolve("driver"));
                var client = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                var venue = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                var requestOut = client.addPublication(CHANNEL, REQUESTS);
                var requestIn = venue.addSubscription(CHANNEL, REQUESTS);
                var replyOut = venue.addPublication(CHANNEL, REPLIES)) {
            await(requestOut::isConnected, "request connection");
            var transport = new AeronVenueFixture.Requests(requestOut, requestIn);
            var bridge = new AeronVenueFlow(feed, orders, replyOut);
            byte[] enter = order(7, 4, 100);

            try (var replyIn = client.addSubscription(CHANNEL, REPLIES)) {
                await(replyOut::isConnected, "reply connection");
                assertEquals("BOOK_UNAVAILABLE", transport.exchange(bridge, replyIn, 'O', enter));
                assertEquals("APPLIED", transport.exchange(bridge, replyIn, 'F', add(1, 10, 100)));
                assertEquals("GAP", transport.exchange(bridge, replyIn, 'F', execute(3, 10, 30)));
                assertTrue(feed.isStale());
                assertEquals(1, feed.view().sequence());
                assertEquals(100, feed.view().book().get(10L).remaining());
                assertEquals("BOOK_UNAVAILABLE", transport.exchange(bridge, replyIn, 'O', enter));

                assertEquals("APPLIED", transport.exchange(bridge, replyIn, 'F', add(2, 20, 200)));
                assertEquals("BOOK_UNAVAILABLE", transport.exchange(bridge, replyIn, 'O', enter));
                assertEquals("APPLIED", transport.exchange(bridge, replyIn, 'F', execute(3, 10, 30)));
                assertEquals("DUPLICATE", transport.exchange(bridge, replyIn, 'F', execute(3, 10, 30)));
                assertEquals(3, feed.view().sequence());
                assertEquals(70, feed.view().book().get(10L).remaining());
                assertFalse(feed.isStale());
                assertEquals(0, orders.openOrders());
                assertEquals(0, orders.reserved());
                assertEquals(0, bridge.unpublishedReplies());
            }

            // Let Aeron observe the disconnect. The order can reach the venue, but its reply cannot reach the client.
            await(() -> !replyOut.isConnected(), "reply disconnect");
            transport.send(bridge, 'O', enter);
            assertEquals(400, orders.reserved());
            assertEquals(1, orders.openOrders());
            assertEquals(1, bridge.unpublishedReplies());

            try (var replyIn = client.addSubscription(CHANNEL, REPLIES)) {
                await(replyOut::isConnected, "reply reconnect");
                assertEquals("GAP", transport.exchange(bridge, replyIn, 'F', execute(5, 10, 1)));
                assertTrue(feed.isStale());

                // The new wire correlation still carries the same OUCH business reference and payload.
                assertEquals("ACCEPTED", transport.exchange(bridge, replyIn, 'O', enter));
                assertEquals("CONFLICT", transport.exchange(bridge, replyIn, 'O', order(7, 5, 100)));
                assertEquals("BOOK_UNAVAILABLE", transport.exchange(bridge, replyIn, 'O', order(8, 1, 100)));
                assertEquals(400, orders.reserved());
                assertEquals(1, orders.openOrders());

                byte[] cancel = ByteBuffer.allocate(9).put((byte) 'X').putInt(7).putInt(0).array();
                assertEquals("CANCELLED", transport.exchange(bridge, replyIn, 'O', cancel));
                assertEquals("CANCELLED", transport.exchange(bridge, replyIn, 'O', cancel));
                assertEquals(0, orders.openOrders());
                assertEquals(0, orders.reserved());
                assertEquals(1, bridge.unpublishedReplies());
                assertEquals(70, feed.view().book().get(10L).remaining());
            }
        }
    }
}
