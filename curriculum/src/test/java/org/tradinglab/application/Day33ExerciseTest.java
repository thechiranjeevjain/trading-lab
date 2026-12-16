package org.tradinglab.application;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.tradinglab.application.ServiceMetrics.*;

@Timeout(10)
class Day33ExerciseTest {
    @Test void exposesLowCardinalityQuantitiesAndSeconds() {
        var metrics = encode(new Counters(10,2,6,20,5_000_000));
        assertTrue(metrics.contains("tradinglab_rejected_total 2\n"));
        assertTrue(metrics.contains("# TYPE tradinglab_queue_depth gauge\ntradinglab_queue_depth 6\n"));
        assertTrue(metrics.contains("tradinglab_sample_max_seconds 0.005\n"));
        assertThrows(IllegalArgumentException.class,() -> encode(new Counters(10,11,6,2,0)));
    }
}
