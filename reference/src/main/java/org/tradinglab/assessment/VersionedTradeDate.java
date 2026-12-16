package org.tradinglab.assessment;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Optional;

public final class VersionedTradeDate {
    public enum Mode { LEGACY, ISO }

    private VersionedTradeDate() {}

    /** Decode the date selected by the request's explicit API mode. Invalid input is an empty result. */
    public static Optional<LocalDate> parse(Mode mode, String input) {
        if (mode == null || input == null) return Optional.empty();
        String shape = mode == Mode.LEGACY ? "[0-9]{2}-[0-9]{2}-[0-9]{4}" : "[0-9]{4}-[0-9]{2}-[0-9]{2}";
        if (!input.matches(shape)) return Optional.empty();
        var format = mode == Mode.LEGACY ? DateTimeFormatter.ofPattern("dd-MM-uuuu", Locale.ROOT)
                .withResolverStyle(ResolverStyle.STRICT) : DateTimeFormatter.ISO_LOCAL_DATE;
        try {
            LocalDate date = LocalDate.parse(input, format);
            return date.getYear() >= 1 ? Optional.of(date) : Optional.empty();
        } catch (DateTimeParseException malformed) {
            return Optional.empty();
        }
    }
}
