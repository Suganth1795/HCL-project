package com.hcl.realestate.core.util;

import com.hcl.realestate.core.model.Lease;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Date/Time and Optional utility for Lease expiry, grace periods, and IST/UTC conversions (Day 15).
 * Strictly uses java.time API (zero java.util.Date).
 */
public final class SubscriptionCalculator {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    public static final ZoneId UTC_ZONE = ZoneId.of("UTC");
    public static final DateTimeFormatter ISO_DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z");

    private SubscriptionCalculator() {
    }

    /**
     * Computes remaining days until lease expiry from referenceDate (0 if already expired).
     */
    public static long daysRemaining(Lease lease, LocalDate referenceDate) {
        LocalDate endDate = Optional.ofNullable(lease)
                .map(Lease::getEndDate)
                .orElseThrow(() -> new IllegalArgumentException("Lease and endDate must not be null."));
        LocalDate ref = Optional.ofNullable(referenceDate).orElse(LocalDate.now());
        long diff = ChronoUnit.DAYS.between(ref, endDate);
        return Math.max(0L, diff);
    }

    /**
     * Computes grace period end date (dueDate + graceDays).
     */
    public static LocalDate calculateGracePeriodEnd(LocalDate dueDate, int graceDays) {
        LocalDate base = Optional.ofNullable(dueDate)
                .orElseThrow(() -> new IllegalArgumentException("Due date must not be null."));
        if (graceDays < 0) {
            throw new IllegalArgumentException("Grace days cannot be negative.");
        }
        return base.plusDays(graceDays);
    }

    /**
     * Checks whether a lease is within its renewal notice window (e.g. <= 30 days left).
     */
    public static boolean isWithinRenewalWindow(Lease lease, LocalDate referenceDate, int noticeWindowDays) {
        long remaining = daysRemaining(lease, referenceDate);
        return remaining > 0 && remaining <= noticeWindowDays;
    }

    /**
     * Converts a local IST timestamp to UTC ZonedDateTime.
     */
    public static ZonedDateTime convertIstToUtc(LocalDateTime istDateTime) {
        LocalDateTime dt = Optional.ofNullable(istDateTime)
                .orElseThrow(() -> new IllegalArgumentException("Timestamp must not be null."));
        return dt.atZone(IST_ZONE).withZoneSameInstant(UTC_ZONE);
    }

    /**
     * Computes hours elapsed between two timestamps using Duration.
     */
    public static long hoursBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end timestamps must not be null.");
        }
        return Duration.between(start, end).toHours();
    }
}
