package org.tradinglab.adapter.fix;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocalFixTest {
    @Test
    @Timeout(25)
    void negotiatesALocalSessionAndRejectsDuplicateOrderIntent() throws Exception {
        assertEquals(List.of("fill-lab-1","reject-lab-1"),LocalFix.exchange());
    }
}
