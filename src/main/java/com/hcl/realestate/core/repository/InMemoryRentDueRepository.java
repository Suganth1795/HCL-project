package com.hcl.realestate.core.repository;

import com.hcl.realestate.core.model.BaseEntity;
import com.hcl.realestate.core.model.RentDue;
import com.hcl.realestate.core.util.Constants;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory repository for RentDue entities.
 */
public class InMemoryRentDueRepository extends InMemoryGenericRepository<RentDue, Long> implements RentDueRepository {

    private final AtomicLong sequence;

    public InMemoryRentDueRepository() {
        this(new AtomicLong(1000L));
    }

    public InMemoryRentDueRepository(AtomicLong sequence) {
        super(BaseEntity::getId, BaseEntity::setId, sequence::incrementAndGet);
        this.sequence = sequence;
    }

    @Override
    public RentDue save(RentDue entity) {
        RentDue saved = super.save(entity);
        if (saved.getId() != null && saved.getId() >= sequence.get()) {
            sequence.set(saved.getId() + 1);
        }
        return saved;
    }

    @Override
    public List<RentDue> findByLeaseId(Long leaseId) {
        if (leaseId == null) return List.of();
        return findAll().stream()
                .filter(d -> leaseId.equals(d.getLeaseId()))
                .toList();
    }

    @Override
    public List<RentDue> findByTenantId(Long tenantId) {
        if (tenantId == null) return List.of();
        return findAll().stream()
                .filter(d -> tenantId.equals(d.getTenantId()))
                .toList();
    }

    @Override
    public List<RentDue> findByStatus(String status) {
        if (status == null) return List.of();
        return findAll().stream()
                .filter(d -> status.equalsIgnoreCase(d.getStatus()))
                .toList();
    }

    @Override
    public List<RentDue> findOverdueAsOf(LocalDate referenceDate) {
        if (referenceDate == null) return List.of();
        return findAll().stream()
                .filter(d -> !Constants.RENT_PAID.equalsIgnoreCase(d.getStatus()))
                .filter(d -> d.getDueDate() != null && d.getDueDate().isBefore(referenceDate))
                .toList();
    }
}
