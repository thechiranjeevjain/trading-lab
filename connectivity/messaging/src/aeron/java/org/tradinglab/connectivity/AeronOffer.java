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
        // TODO Day 27: classify Aeron offer results, honor interruption and enforce the attempt budget.
        throw new UnsupportedOperationException("Day 27 Aeron offer policy");
    }
}
