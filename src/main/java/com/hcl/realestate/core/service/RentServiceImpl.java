package com.hcl.realestate.core.service;

import com.hcl.realestate.core.exception.InvalidStateTransitionException;
import com.hcl.realestate.core.exception.UnauthorizedAccessException;
import com.hcl.realestate.core.model.Lease;
import com.hcl.realestate.core.model.RentDue;
import com.hcl.realestate.core.repository.InMemoryRentDueRepository;
import com.hcl.realestate.core.repository.RentDueRepository;
import com.hcl.realestate.core.util.Constants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Concrete implementation of FR7 (Monthly Rent Due Engine) & FR8 (Tenant Portal).
 */
public class RentServiceImpl implements RentService {

    private final RentDueRepository rentDueRepository;

    public RentServiceImpl() {
        this(new InMemoryRentDueRepository());
    }

    public RentServiceImpl(RentDueRepository rentDueRepository) {
        this.rentDueRepository = (rentDueRepository != null) ? rentDueRepository : new InMemoryRentDueRepository();
    }

    @Override
    public List<RentDue> generateMonthlySchedule(Lease lease) {
        if (lease == null || lease.getStartDate() == null || lease.getEndDate() == null) {
            throw new IllegalArgumentException("Lease and lease dates must not be null.");
        }
        if (!lease.isActive()) {
            throw new InvalidStateTransitionException(
                    lease.getStatus(), Constants.RENT_PENDING, "Cannot generate rent schedule for non-active lease.");
        }

        int months = Math.max(1, lease.getDurationInMonths());
        List<RentDue> existing = rentDueRepository.findByLeaseId(lease.getId());
        if (!existing.isEmpty()) {
            return Collections.unmodifiableList(existing);
        }

        List<RentDue> generated = new ArrayList<>();
        LocalDate firstMonthBase = lease.getStartDate().withDayOfMonth(
                Math.min(Constants.RENT_DUE_DAY_OF_MONTH, lease.getStartDate().lengthOfMonth()));

        for (int i = 1; i <= months; i++) {
            LocalDate dueDate = firstMonthBase.plusMonths(i - 1L);
            RentDue due = new RentDue(
                    null,
                    lease.getId(),
                    lease.getTenantId(),
                    lease.getPropertyId(),
                    i,
                    dueDate,
                    lease.getMonthlyRent(),
                    Constants.RENT_PENDING
            );
            generated.add(rentDueRepository.save(due));
        }
        return Collections.unmodifiableList(generated);
    }

    @Override
    public int markOverdueDues(LocalDate referenceDate) {
        if (referenceDate == null) {
            return 0;
        }
        List<RentDue> overdue = rentDueRepository.findOverdueAsOf(referenceDate);
        int updatedCount = 0;
        for (RentDue due : overdue) {
            if (!Constants.RENT_OVERDUE.equalsIgnoreCase(due.getStatus())) {
                due.setStatus(Constants.RENT_OVERDUE);
                rentDueRepository.save(due);
                updatedCount++;
            }
        }
        return updatedCount;
    }

    @Override
    public RentDue payRent(Long dueId, Long tenantId, String paymentReference) {
        RentDue due = rentDueRepository.findById(dueId)
                .orElseThrow(() -> new IllegalArgumentException("Rent due not found for ID: " + dueId));

        if (tenantId == null || !tenantId.equals(due.getTenantId())) {
            throw new UnauthorizedAccessException("Tenant #" + tenantId + " is not authorized to pay RentDue #" + dueId);
        }
        if (due.isPaid()) {
            throw new InvalidStateTransitionException(
                    due.getStatus(), Constants.RENT_PAID, "RentDue #" + dueId + " is already paid.");
        }
        if (paymentReference == null || paymentReference.isBlank()) {
            throw new IllegalArgumentException("Payment reference must not be blank.");
        }

        due.setStatus(Constants.RENT_PAID);
        due.setPaidAt(LocalDateTime.now());
        due.setPaymentReference(paymentReference.trim());
        return rentDueRepository.save(due);
    }

    @Override
    public List<RentDue> getDuesForTenant(Long tenantId) {
        return rentDueRepository.findByTenantId(tenantId);
    }

    @Override
    public List<RentDue> getPaymentHistoryForTenant(Long tenantId) {
        return rentDueRepository.findByTenantId(tenantId).stream()
                .filter(RentDue::isPaid)
                .toList();
    }

    @Override
    public Optional<RentDue> findById(Long dueId) {
        return rentDueRepository.findById(dueId);
    }
}
