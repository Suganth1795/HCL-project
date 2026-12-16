package com.hcl.realestate.core.analytics;

import com.hcl.realestate.core.model.Lease;
import com.hcl.realestate.core.model.Property;
import com.hcl.realestate.core.util.Constants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 14: Streams API (SalesAnalytics) Tests")
class SalesAnalyticsTest {

    private List<Property> sampleProperties() {
        return List.of(
                new Property(1L, 10L, "Bgl Studio", "d", "STUDIO", "Bangalore", "Whitefield", 1, 20000.0, 40000.0, Constants.STATUS_APPROVED),
                new Property(2L, 10L, "Bgl Villa", "d", "VILLA", "Bangalore", "Indiranagar", 4, 80000.0, 160000.0, Constants.STATUS_APPROVED),
                new Property(3L, 11L, "Chn Flat", "d", "APARTMENT", "Chennai", "ECR", 2, 40000.0, 80000.0, Constants.STATUS_APPROVED),
                new Property(4L, 11L, "Draft Flat", "d", "APARTMENT", "Mumbai", "Powai", 2, 60000.0, 120000.0, Constants.STATUS_DRAFT)
        );
    }

    @Test
    @DisplayName("Computes city revenue grouping, summary statistics, joined cities, and rent index")
    void testStreamCollectorsAnalytics() {
        List<Property> props = sampleProperties();

        Map<String, Double> byCity = SalesAnalytics.monthlyRentPotentialByCity(props);
        assertEquals(100000.0, byCity.get("Bangalore"));
        assertEquals(40000.0, byCity.get("Chennai"));
        assertFalse(byCity.containsKey("Mumbai"));

        DoubleSummaryStatistics stats = SalesAnalytics.rentStatistics(props);
        assertEquals(3, stats.getCount());
        assertEquals(140000.0, stats.getSum());
        assertEquals(20000.0, stats.getMin());
        assertEquals(80000.0, stats.getMax());

        assertEquals("Bangalore, Chennai", SalesAnalytics.joinedAvailableCities(props));

        Map<Long, Double> rentIndex = SalesAnalytics.propertyRentIndex(props);
        assertEquals(80000.0, rentIndex.get(2L));

        List<Property> top = SalesAnalytics.topPremiumProperties(props, 2);
        assertEquals(2, top.size());
        assertEquals(2L, top.get(0).getId());
    }

    @Test
    @DisplayName("Partitions leases by active status")
    void testPartitionLeases() {
        List<Lease> leases = List.of(
                new Lease(1L, 101L, 55L, 1L, LocalDate.now(), LocalDate.now().plusYears(1), 30000, 60000, Constants.LEASE_ACTIVE),
                new Lease(2L, 102L, 56L, 1L, LocalDate.now().minusYears(1), LocalDate.now(), 25000, 50000, Constants.LEASE_EXPIRED)
        );

        Map<Boolean, List<Lease>> partitioned = SalesAnalytics.partitionLeasesByActiveStatus(leases);
        assertEquals(1, partitioned.get(true).size());
        assertEquals(1, partitioned.get(false).size());
    }
}
