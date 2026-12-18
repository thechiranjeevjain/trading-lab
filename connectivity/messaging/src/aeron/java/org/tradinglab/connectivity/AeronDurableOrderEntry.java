package org.tradinglab.connectivity;

import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import org.tradinglab.exchange.DurableOrderFlow;
import org.tradinglab.exchange.DurableOrderFlow.Receipt;

/** Maps a single synthetic OUCH buy account to the existing Day 41 durable order owner. */
final class AeronDurableOrderEntry {
    private static final String CLIENT_ORDER_ID = "LABORDER      ";
    private final DurableOrderFlow flow;
    private final Consumer<Receipt> beforeReply;

    AeronDurableOrderEntry(DurableOrderFlow flow, Consumer<Receipt> beforeReply) {
        this.flow = Objects.requireNonNull(flow);
        this.beforeReply = Objects.requireNonNull(beforeReply);
    }

    String accept(byte[] message, boolean bookAvailable) {
        if (message.length > 0 && message[0] == 'X') {
            return "UNSUPPORTED_ORDER";
        }
        var order = OuchOrderEntry.decodeEnter(ByteBuffer.wrap(message));
        if (order == null) {
            return "MALFORMED";
        }
        if (order.side() != 'B' || !CLIENT_ORDER_ID.equals(order.clientOrderId())) {
            return "UNSUPPORTED_ORDER";
        }
        Receipt receipt;
        try {
            receipt = submit(order, bookAvailable);
        } catch (IllegalArgumentException | ArithmeticException invalid) {
            return "REJECT invalid command";
        } catch (RejectedExecutionException busy) {
            return "RETRY_LATER";
        } catch (TimeoutException timeout) {
            return "OUTCOME_UNKNOWN";
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return "OUTCOME_UNKNOWN";
        } catch (ExecutionException failure) {
            return switch (failure.getCause()) {
                case DurableOrderFlow.BookUnavailable unavailable -> "BOOK_UNAVAILABLE";
                case DurableOrderFlow.Fenced fenced -> "FENCED";
                case IllegalArgumentException rejected -> "REJECT " + rejected.getMessage();
                default -> "OUTCOME_UNKNOWN";
            };
        }
        beforeReply.accept(receipt);
        return DurableOrderGateway.receiptLine(receipt);
    }

    private Receipt submit(OuchOrderEntry.Enter order, boolean bookAvailable)
            throws InterruptedException, ExecutionException, TimeoutException {
        // TODO Day 41: preserve the OUCH reference as the durable command ID.
        // Pass the feed decision to the order owner and wait within a finite acknowledgement budget.
        throw new UnsupportedOperationException("Day 41 Aeron-to-durable order mapping");
    }
}
