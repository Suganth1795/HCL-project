package com.hcl.realestate.core.concurrency;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 16: Concurrency Essentials (PriceAggregator) Tests")
class PriceAggregatorTest {

    @Test
    @DisplayName("Parallel CompletableFuture aggregation is faster than sequential and handles failures")
    void testParallelAggregationAndFailureRecovery() {
        PriceAggregator aggregator = new PriceAggregator();

        List<Supplier<PriceAggregator.SupplierQuote>> suppliers = List.of(
                PriceAggregator.simulatedSlowSupplier("MagicBricks", 42000.0, 120, false),
                PriceAggregator.simulatedSlowSupplier("99acres", 46000.0, 120, false),
                PriceAggregator.simulatedSlowSupplier("NoBroker", 0.0, 120, true)
        );

        PriceAggregator.AggregationResult seq = aggregator.fetchSequential(suppliers);
        PriceAggregator.AggregationResult par = aggregator.fetchParallel(suppliers);

        assertEquals(3, seq.quotes().size());
        assertEquals(3, par.quotes().size());
        assertTrue(par.quotes().stream().anyMatch(PriceAggregator.SupplierQuote::fallbackUsed),
                "Failing supplier should recover via fallback");
        assertTrue(par.durationMillis() < seq.durationMillis(),
                "Parallel execution (" + par.durationMillis() + "ms) should be faster than sequential (" + seq.durationMillis() + "ms)");
    }
}
