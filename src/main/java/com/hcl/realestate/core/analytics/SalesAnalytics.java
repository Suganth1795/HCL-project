package com.hcl.realestate.core.analytics;

import com.hcl.realestate.core.model.Lease;
import com.hcl.realestate.core.model.Property;
import com.hcl.realestate.core.util.Constants;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Streams API & Collectors analytics engine for Real Estate listings and leases (Day 14).
 * Demonstrates:
 * - Pure functional stream pipelines with zero external mutation
 * - Collectors: groupingBy, summingDouble, summarizingDouble, partitioningBy, joining, toMap
 */
public class SalesAnalytics {

    private SalesAnalytics() {
        // Utility class
    }

    /**
     * Computes total potential monthly rental revenue grouped by city for approved listings.
     */
    public static Map<String, Double> monthlyRentPotentialByCity(List<Property> properties) {
        return properties.stream()
                .filter(p -> Constants.STATUS_APPROVED.equalsIgnoreCase(p.getStatus()))
                .filter(p -> p.getCity() != null)
                .collect(Collectors.groupingBy(
                        p -> p.getCity().trim(),
                        Collectors.summingDouble(Property::getMonthlyRent)
                ));
    }

    /**
     * Computes summary statistics (count, sum, min, average, max) across approved property rents.
     */
    public static DoubleSummaryStatistics rentStatistics(List<Property> properties) {
        return properties.stream()
                .filter(p -> Constants.STATUS_APPROVED.equalsIgnoreCase(p.getStatus()))
                .collect(Collectors.summarizingDouble(Property::getMonthlyRent));
    }

    /**
     * Partitions leases into active (true) vs inactive (false) using Collectors.partitioningBy.
     */
    public static Map<Boolean, List<Lease>> partitionLeasesByActiveStatus(List<Lease> leases) {
        return leases.stream()
                .collect(Collectors.partitioningBy(Lease::isActive));
    }

    /**
     * Returns top N highest-rent properties sorted descending.
     */
    public static List<Property> topPremiumProperties(List<Property> properties, int limit) {
        return properties.stream()
                .sorted(Comparator.comparingDouble(Property::getMonthlyRent).reversed())
                .limit(Math.max(0, limit))
                .toList();
    }

    /**
     * Returns a comma-joined sorted list of distinct cities.
     */
    public static String joinedAvailableCities(List<Property> properties) {
        return properties.stream()
                .filter(p -> Constants.STATUS_APPROVED.equalsIgnoreCase(p.getStatus()))
                .map(Property::getCity)
                .filter(c -> c != null && !c.isBlank())
                .map(String::trim)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.joining(", "));
    }

    /**
     * Builds an immutable map of Property ID -> Monthly Rent using Collectors.toMap.
     */
    public static Map<Long, Double> propertyRentIndex(List<Property> properties) {
        return properties.stream()
                .filter(p -> p.getId() != null)
                .collect(Collectors.toMap(
                        Property::getId,
                        Property::getMonthlyRent,
                        (existing, replacement) -> replacement
                ));
    }
}
