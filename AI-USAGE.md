# AI Usage & Code Review Log

**Project**: JFS-16 Real Estate Listing and Rental Management System  
**Purpose**: Track AI-assisted boilerplate generation, critical code review findings, and verified corrections across Core Java, Modern Java, and SQL.

---

## 1. Day 11 — Core Java AI Integration & Review Table

Generated `RentDue`, `RentDueRepository`, `InMemoryRentDueRepository`, and `RentServiceImpl` for FR7 & FR8, then performed a manual line-by-line review against Java best practices.

| # | Component / Method | AI-Generated Issue Found | Severity | Fix Applied | Verification |
| :-: | :--- | :--- | :---: | :--- | :--- |
| 1 | `RentDue.setAmountDue(double)` | Accepted negative rent amounts (`amountDue < 0`) without validation guard. | High | Added `IllegalArgumentException` guard when `amountDue < 0`. | Verified via unit test & encapsulation check. |
| 2 | `RentDue.equals()` & `hashCode()` | Initial draft included mutable `status` and `paidAt` fields in `hashCode()`, risking lost entries in `HashSet`/`HashMap`. | Critical | Bound `equals()`/`hashCode()` strictly to immutable `id` (or `(leaseId, installmentNumber)`). | Verified collection identity stability. |
| 3 | `RentServiceImpl.generateMonthlySchedule()` | Returned internal mutable `ArrayList` directly, allowing callers to mutate service state. | Medium | Wrapped return list with `Collections.unmodifiableList(...)`. | Verified immutability contract. |
| 4 | `RentServiceImpl.generateMonthlySchedule()` | Used `LocalDate.withDayOfMonth(5)` without checking short months or duplicate generation for the same lease. | High | Added `Math.min(day, lengthOfMonth())` and idempotency check via `findByLeaseId()`. | `RentServiceTest.testGenerateMonthlySchedule` passed. |
| 5 | `RentServiceImpl.payRent()` | Missing authorization check allowed any `tenantId` to settle another tenant's `RentDue` (IDOR vulnerability). | Critical | Added `UnauthorizedAccessException` check verifying `tenantId.equals(due.getTenantId())` and `InvalidStateTransitionException` for double-pay. | `RentServiceTest.testPayRentValidation` passed. |
