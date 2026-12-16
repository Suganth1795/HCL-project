package com.hcl.realestate.core.service;

import com.hcl.realestate.core.exception.InvalidStateTransitionException;
import com.hcl.realestate.core.exception.UnauthorizedAccessException;
import com.hcl.realestate.core.model.Lease;
import com.hcl.realestate.core.model.RentDue;
import com.hcl.realestate.core.util.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Rent Service (FR7 & FR8) Tests")
class RentServiceTest {

    private RentServiceImpl rentService;
    private Lease activeLease;

    @BeforeEach
    void setUp() {
        rentService = new RentServiceImpl();
        activeLease = new Lease(701L, 101L, 55L, 1L,
                LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1),
                45000.0, 90000.0, Constants.LEASE_ACTIVE);
    }

    @Test
    @DisplayName("FR7: generates 12 monthly rent dues with due day 5")
    void testGenerateMonthlySchedule() {
        List<RentDue> dues = rentService.generateMonthlySchedule(activeLease);
        assertEquals(12, dues.size());
        assertEquals(LocalDate.of(2026, 1, 5), dues.get(0).getDueDate());
        assertEquals(LocalDate.of(2026, 12, 5), dues.get(11).getDueDate());
        assertEquals(Constants.RENT_PENDING, dues.get(0).getStatus());
    }

    @Test
    @DisplayName("FR7: marks past-due pending entries as OVERDUE")
    void testMarkOverdueDues() {
        rentService.generateMonthlySchedule(activeLease);
        int marked = rentService.markOverdueDues(LocalDate.of(2026, 3, 10));
        assertEquals(3, marked);
    }

    @Test
    @DisplayName("FR8: tenant can pay pending rent due and view payment history")
    void testPayRentAndHistory() {
        List<RentDue> dues = rentService.generateMonthlySchedule(activeLease);
        Long firstDueId = dues.get(0).getId();

        RentDue paid = rentService.payRent(firstDueId, 55L, "UPI-123456");
        assertTrue(paid.isPaid());
        assertEquals("UPI-123456", paid.getPaymentReference());
        assertNotNull(paid.getPaidAt());

        List<RentDue> history = rentService.getPaymentHistoryForTenant(55L);
        assertEquals(1, history.size());
    }

    @Test
    @DisplayName("FR8: unauthorized tenant or double payment throws domain exception")
    void testPayRentValidation() {
        List<RentDue> dues = rentService.generateMonthlySchedule(activeLease);
        Long firstDueId = dues.get(0).getId();

        assertThrows(UnauthorizedAccessException.class,
                () -> rentService.payRent(firstDueId, 999L, "UPI-123"));

        rentService.payRent(firstDueId, 55L, "UPI-123");
        assertThrows(InvalidStateTransitionException.class,
                () -> rentService.payRent(firstDueId, 55L, "UPI-456"));
    }
}
