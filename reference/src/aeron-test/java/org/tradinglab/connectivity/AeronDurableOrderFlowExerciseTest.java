package org.tradinglab.connectivity;

import io.aeron.Aeron;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.tradinglab.exchange.DurableOrderFlow;
import org.tradinglab.exchange.DurableOrderFlow.Balances;
import org.tradinglab.exchange.DurableOrderFlow.Receipt;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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

@Timeout(40)
class AeronDurableOrderFlowExerciseTest {
    private static final Receipt RECEIPT = new Receipt(1, 7, 110_004, 5);
    private static final Balances EMPTY = new Balances(0, 0, 2_000_000, 0, 0, 20);
    private static final Balances SETTLED = new Balances(1, 1, 1_449_980, 5, 550_020, 15);

    @Test
    void replaysAnItchGapAndReturnsTheDay41ReceiptAfterReopeningTheJournal(@TempDir Path temp) throws Exception {
        var feed = new ItchRecovery(7);
        Path journalDirectory = Files.createDirectory(temp.resolve("venue"));
        Path journal = journalDirectory.resolve(DurableOrderFlow.JOURNAL);
        byte[] enter = order(7, 5, 110_010);

        try (var driver = AeronVenueFixture.launch(temp.resolve("driver"));
                var client = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                var venue = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                var requestOut = client.addPublication(CHANNEL, REQUESTS);
                var requestIn = venue.addSubscription(CHANNEL, REQUESTS);
                var replyOut = venue.addPublication(CHANNEL, REPLIES)) {
            await(requestOut::isConnected, "request connection");
            var requests = new AeronVenueFixture.Requests(requestOut, requestIn);
            try (var flow = DurableOrderFlow.open(journalDirectory)) {
                var bridge = AeronVenueFlow.forDurableOrders(feed, flow, replyOut);
                try (var replyIn = client.addSubscription(CHANNEL, REPLIES)) {
                    await(replyOut::isConnected, "initial reply connection");
                    assertEquals("APPLIED", requests.exchange(bridge, replyIn, 'F', add(1, 10, 100)));
                    assertEquals("GAP", requests.exchange(bridge, replyIn, 'F', execute(3, 10, 30)));
                    assertEquals("BOOK_UNAVAILABLE", requests.exchange(bridge, replyIn, 'O', enter));
                    assertEquals(EMPTY, flow.balances().get(5, TimeUnit.SECONDS));
                    assertTrue(flow.committedReceipts().get(5, TimeUnit.SECONDS).isEmpty());
                    assertEquals(1, feed.lastAppliedSequence());

                    assertEquals("APPLIED", requests.exchange(bridge, replyIn, 'F', add(2, 20, 200)));
                    assertEquals("APPLIED", requests.exchange(bridge, replyIn, 'F', execute(3, 10, 30)));
                    assertEquals("DUPLICATE", requests.exchange(bridge, replyIn, 'F', execute(3, 10, 30)));
                    assertEquals(3, feed.lastAppliedSequence());
                    assertEquals(70, feed.view().book().get(10L).remaining());
                    assertFalse(feed.isStale());
                    assertEquals(0, bridge.unpublishedReplies());
                }

                await(() -> !replyOut.isConnected(), "reply disconnect");
                requests.send(bridge, 'O', enter);
                assertEquals(1, bridge.unpublishedReplies());
                assertCommittedOnce(flow);
            }

            byte[] committed = Files.readAllBytes(journal);
            assertTrue(committed.length > 0);
            try (var restarted = DurableOrderFlow.open(journalDirectory);
                    var replyIn = client.addSubscription(CHANNEL, REPLIES)) {
                var bridge = AeronVenueFlow.forDurableOrders(feed, restarted, replyOut);
                await(replyOut::isConnected, "reply reconnect");
                assertCommittedOnce(restarted);
                assertEquals("GAP", requests.exchange(bridge, replyIn, 'F', execute(5, 10, 1)));
                assertTrue(feed.isStale());

                assertEquals("RECEIPT 1 7 110004 5", requests.exchange(bridge, replyIn, 'O', enter));
                assertEquals("REJECT command ID conflict",
                        requests.exchange(bridge, replyIn, 'O', order(7, 6, 110_010)));
                assertEquals("BOOK_UNAVAILABLE", requests.exchange(bridge, replyIn, 'O', order(8, 1, 110_010)));
                assertEquals(0, bridge.unpublishedReplies());
                assertCommittedOnce(restarted);
            }
            assertArrayEquals(committed, Files.readAllBytes(journal));
        }
    }

    private static void assertCommittedOnce(DurableOrderFlow flow) throws Exception {
        assertEquals(List.of(RECEIPT), flow.committedReceipts().get(5, TimeUnit.SECONDS));
        assertEquals(SETTLED, flow.balances().get(5, TimeUnit.SECONDS));
    }
}
