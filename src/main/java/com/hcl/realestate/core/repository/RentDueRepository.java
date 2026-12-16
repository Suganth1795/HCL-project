package com.hcl.realestate.core.repository;

import com.hcl.realestate.core.model.RentDue;

import java.time.LocalDate;
import java.util.List;

/**
 * Domain repository interface for monthly RentDue records (FR7 & FR8).
 */
public interface RentDueRepository extends CrudRepository<RentDue, Long> {

    List<RentDue> findByLeaseId(Long leaseId);

    List<RentDue> findByTenantId(Long tenantId);

    List<RentDue> findByStatus(String status);

    List<RentDue> findOverdueAsOf(LocalDate referenceDate);
}
