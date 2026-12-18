package org.tradinglab.connectivity;

import io.aeron.Publication;
import java.util.function.LongSupplier;

public final class AeronOffer {
    private AeronOffer() {}

    /**
     * Retry the same fragment within an attempt budget. The idle callback must return promptly.
     * Return the enqueue position or last Aeron result. Preserve the interrupt flag on cancellation.
     */
    public static long send(LongSupplier offer, Runnable idle, int maxAttempts) throws InterruptedException {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("Positive offer budget required");
        }
        for (int attempt = 1; ; attempt++) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException("Aeron send interrupted");
            }
            long result = offer.getAsLong();
            boolean retry = result == Publication.NOT_CONNECTED
                    || result == Publication.BACK_PRESSURED || result == Publication.ADMIN_ACTION;
            if (!retry || attempt == maxAttempts) {
                return result;
            }
            idle.run();
        }
    }
}
