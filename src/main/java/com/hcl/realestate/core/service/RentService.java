package com.hcl.realestate.core.service;

import com.hcl.realestate.core.model.Lease;
import com.hcl.realestate.core.model.RentDue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface implementing FR7 (Monthly Rent Due Engine) and FR8 (Tenant Portal).
 */
public interface RentService {

    /**
     * FR7: Generates monthly rent due installments for the full tenure of an active lease.
     *
     * @param lease active lease agreement
     * @return unmodifiable list of generated RentDue entries
     */
    List<RentDue> generateMonthlySchedule(Lease lease);

    /**
     * FR7: Evaluates pending dues against referenceDate and marks past-due entries OVERDUE.
     *
     * @param referenceDate date to check against
     * @return count of dues transitioned to OVERDUE
     */
    int markOverdueDues(LocalDate referenceDate);

    /**
     * FR8: Processes rent payment for a given due ID.
     *
     * @param dueId            rent due identifier
     * @param tenantId         paying tenant identifier
     * @param paymentReference payment transaction reference
     * @return updated paid RentDue record
     */
    RentDue payRent(Long dueId, Long tenantId, String paymentReference);

    /**
     * FR8: Retrieves all rent dues (pending, paid, overdue) for a tenant.
     */
    List<RentDue> getDuesForTenant(Long tenantId);

    /**
     * FR8: Retrieves paid rent receipts for a tenant.
     */
    List<RentDue> getPaymentHistoryForTenant(Long tenantId);

    /**
     * Looks up a single RentDue by ID.
     */
    Optional<RentDue> findById(Long dueId);
}
