package org.tradinglab.assessment;

import java.time.LocalDate;
import java.util.Optional;

public final class VersionedTradeDate {
    public enum Mode { LEGACY, ISO }

    private VersionedTradeDate() {}

    /** Decode the date selected by the request's explicit API mode. Invalid input is an empty result. */
    public static Optional<LocalDate> parse(Mode mode, String input) {
        throw new UnsupportedOperationException("Senior API contract round");
    }
}
