package org.tradinglab.assessment;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.assessment.VersionedTradeDate.Mode.*;

class SeniorApiContractExerciseTest {
    @Test void bothWireFormatsMapToTheSameDomainDate() {
        var date = Optional.of(LocalDate.of(2028, 2, 29));
        assertEquals(date, VersionedTradeDate.parse(LEGACY, "29-02-2028"));
        assertEquals(date, VersionedTradeDate.parse(ISO, "2028-02-29"));
    }

    @Test void wrongModeAndInvalidDatesFailExplicitly() {
        assertTrue(VersionedTradeDate.parse(LEGACY, "2028-02-29").isEmpty());
        assertTrue(VersionedTradeDate.parse(ISO, "29-02-2028").isEmpty());
        assertTrue(VersionedTradeDate.parse(LEGACY, "29-02-2027").isEmpty());
        assertTrue(VersionedTradeDate.parse(ISO, "2028-02-30").isEmpty());
        assertTrue(VersionedTradeDate.parse(ISO, "0000-01-01").isEmpty());
        assertTrue(VersionedTradeDate.parse(ISO, " 2028-02-29").isEmpty());
        assertTrue(VersionedTradeDate.parse(null, "2028-02-29").isEmpty());
        assertTrue(VersionedTradeDate.parse(ISO, null).isEmpty());
    }
}
