package com.hcl.realestate.core.modern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 17: Java 9-21 Features (ModernJavaLab) Tests")
class ModernJavaLabTest {

    @Test
    @DisplayName("Sealed interface switch expression handles all status subtypes")
    void testSealedSwitchExpression() {
        assertEquals("Draft created by Rajesh",
                ModernJavaLab.describeStatus(new ModernJavaLab.Draft("Rajesh")));
        assertEquals("Pending admin review (queue #2)",
                ModernJavaLab.describeStatus(new ModernJavaLab.PendingReview(2)));
        assertEquals("Live & approved by Admin1",
                ModernJavaLab.describeStatus(new ModernJavaLab.Approved("Admin1")));
        assertEquals("Rented under Lease #701 to Tenant #55",
                ModernJavaLab.describeStatus(new ModernJavaLab.Rented(701L, 55L)));
        assertEquals("Rejected: Incomplete address",
                ModernJavaLab.describeStatus(new ModernJavaLab.Rejected("Incomplete address")));
        assertEquals("Deactivated by Owner1",
                ModernJavaLab.describeStatus(new ModernJavaLab.Deactivated("Owner1")));
    }

    @Test
    @DisplayName("Immutable collections throw UnsupportedOperationException and Text Block renders cleanly")
    void testImmutableCollectionsAndTextBlocks() {
        List<String> tags = ModernJavaLab.immutableQuickTags();
        assertThrows(UnsupportedOperationException.class, () -> tags.add("MUTATED"));
        assertTrue(ModernJavaLab.SUPPORTED_CITIES.contains("Bangalore"));
        assertEquals("Platform Moderator", ModernJavaLab.ROLE_BADGES.get("ADMIN"));

        var data = new ModernJavaLab.NotificationTemplateData("  Ananya  ", " Marina Bay 3BHK ", " Chennai ", 45000.0);
        String email = ModernJavaLab.buildLeaseConfirmationEmail(data);
        assertTrue(email.contains("Hello Ananya,"));
        assertTrue(email.contains("Marina Bay 3BHK"));
        assertTrue(email.contains("45,000.00"));
    }
}
