package com.hcl.realestate.core.concurrency;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

/**
 * Concurrency Essentials: Parallel Price/Availability Aggregator (Day 16).
 * Demonstrates:
 * - ExecutorService + CompletableFuture.supplyAsync
 * - CompletableFuture.allOf for fan-out/fan-in parallel aggregation
 * - Graceful failure recovery via exceptionally() without crashing the pipeline
 * - Sequential vs Async timing comparison
 */
public class PriceAggregator {

    public record SupplierQuote(String providerName, double estimatedRent, boolean fallbackUsed) {
    }

    public record AggregationResult(List<SupplierQuote> quotes, long durationMillis) {
        public double averageRent() {
            return quotes.stream()
                    .mapToDouble(SupplierQuote::estimatedRent)
                    .average()
                    .orElse(0.0);
        }
    }

    public AggregationResult fetchSequential(List<Supplier<SupplierQuote>> suppliers) {
        Objects.requireNonNull(suppliers, "suppliers must not be null");
        long start = System.nanoTime();
        List<SupplierQuote> results = suppliers.stream()
                .map(s -> {
                    try {
                        return s.get();
                    } catch (RuntimeException ex) {
                        return new SupplierQuote("Fallback-Sequential", 0.0, true);
                    }
                })
                .toList();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        return new AggregationResult(results, elapsedMs);
    }

    public AggregationResult fetchParallel(List<Supplier<SupplierQuote>> suppliers) {
        Objects.requireNonNull(suppliers, "suppliers must not be null");
        long start = System.nanoTime();
        try (ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, suppliers.size()))) {
            List<CompletableFuture<SupplierQuote>> futures = suppliers.stream()
                    .map(supplier -> CompletableFuture.supplyAsync(supplier, executor)
                            .exceptionally(ex -> new SupplierQuote("Fallback-Async", 0.0, true)))
                    .toList();

            CompletableFuture<Void> allDone = CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
            allDone.join();

            List<SupplierQuote> results = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();
            long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
            return new AggregationResult(results, elapsedMs);
        }
    }

    public static Supplier<SupplierQuote> simulatedSlowSupplier(String name, double rent, long delayMillis, boolean shouldFail) {
        return () -> {
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while querying " + name, e);
            }
            if (shouldFail) {
                throw new IllegalStateException("Provider timeout: " + name);
            }
            return new SupplierQuote(name, rent, false);
        };
    }
}
