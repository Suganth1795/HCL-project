package com.hcl.realestate.core.util;

import com.hcl.realestate.core.model.Lease;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 15: Optional & java.time (SubscriptionCalculator) Tests")
class SubscriptionCalculatorTest {

    @Test
    @DisplayName("Calculates remaining days, renewal window, grace period, and IST to UTC conversion")
    void testDateTimeCalculations() {
        Lease lease = new Lease(1L, 101L, 55L, 1L,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                45000.0, 90000.0, Constants.LEASE_ACTIVE);

        assertEquals(21L, SubscriptionCalculator.daysRemaining(lease, LocalDate.of(2026, 12, 10)));
        assertEquals(0L, SubscriptionCalculator.daysRemaining(lease, LocalDate.of(2027, 1, 15)));
        assertTrue(SubscriptionCalculator.isWithinRenewalWindow(lease, LocalDate.of(2026, 12, 10), 30));
        assertFalse(SubscriptionCalculator.isWithinRenewalWindow(lease, LocalDate.of(2026, 6, 1), 30));

        assertEquals(LocalDate.of(2026, 1, 10),
                SubscriptionCalculator.calculateGracePeriodEnd(LocalDate.of(2026, 1, 5), 5));

        ZonedDateTime utc = SubscriptionCalculator.convertIstToUtc(LocalDateTime.of(2026, 5, 1, 15, 30));
        assertEquals(10, utc.getHour());
        assertEquals(0, utc.getMinute());
    }
}
