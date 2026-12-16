package com.hcl.realestate.core.modern;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Java 9-21 Features, Immutable Collections & Modern APIs Lab (Day 17).
 * Demonstrates:
 * - Sealed interface hierarchy with permits & exhaustive pattern-matching switch expressions
 * - Records with compact validation constructors
 * - Text blocks ("""...""") for notification templates
 * - Immutable collections (List.of, Set.of, Map.of)
 * - Modern String APIs (isBlank, strip)
 */
public class ModernJavaLab {

    public sealed interface ListingLifecycleStatus
            permits Draft, PendingReview, Approved, Rented, Rejected, Deactivated {
    }

    public record Draft(String author) implements ListingLifecycleStatus {}
    public record PendingReview(int queuePosition) implements ListingLifecycleStatus {}
    public record Approved(String reviewer) implements ListingLifecycleStatus {}
    public record Rented(Long leaseId, Long tenantId) implements ListingLifecycleStatus {}
    public record Rejected(String reason) implements ListingLifecycleStatus {}
    public record Deactivated(String requestedBy) implements ListingLifecycleStatus {}

    public record NotificationTemplateData(String recipientName, String propertyTitle, String city, double monthlyRent) {
        public NotificationTemplateData {
            if (recipientName == null || recipientName.isBlank()) {
                throw new IllegalArgumentException("Recipient name must not be blank.");
            }
            recipientName = recipientName.strip();
            propertyTitle = (propertyTitle == null) ? "Property" : propertyTitle.strip();
            city = (city == null) ? "N/A" : city.strip();
        }
    }

    public static final Set<String> SUPPORTED_CITIES = Set.of(
            "Bangalore", "Chennai", "Hyderabad", "Mumbai", "Pune", "Gurgaon"
    );

    public static final Map<String, String> ROLE_BADGES = Map.of(
            "ADMIN", "Platform Moderator",
            "OWNER", "Verified Landlord",
            "SEEKER", "Home Seeker",
            "TENANT", "Active Tenant"
    );

    public static List<String> immutableQuickTags() {
        return List.of("VERIFIED", "ZERO_BROKERAGE", "INSTANT_VISIT");
    }

    /**
     * Exhaustive pattern-matching switch expression over sealed ListingLifecycleStatus.
     */
    public static String describeStatus(ListingLifecycleStatus status) {
        return switch (status) {
            case Draft d -> "Draft created by " + d.author();
            case PendingReview p -> "Pending admin review (queue #" + p.queuePosition() + ")";
            case Approved a -> "Live & approved by " + a.reviewer();
            case Rented r -> "Rented under Lease #" + r.leaseId() + " to Tenant #" + r.tenantId();
            case Rejected rj -> "Rejected: " + rj.reason();
            case Deactivated dc -> "Deactivated by " + dc.requestedBy();
        };
    }

    /**
     * Formats an email/SMS notification using a Java Text Block.
     */
    public static String buildLeaseConfirmationEmail(NotificationTemplateData data) {
        return """
                Subject: Lease Confirmation - %s (%s)

                Hello %s,
                Your rental lease for "%s" in %s has been activated.
                Monthly Rent: INR %,.2f

                Regards,
                Real Estate Management Platform
                """.formatted(
                data.propertyTitle(),
                data.city(),
                data.recipientName(),
                data.propertyTitle(),
                data.city(),
                data.monthlyRent()
        );
    }
}
