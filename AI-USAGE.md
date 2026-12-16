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

---

## 2. Day 23 — Modern Java Streams & SQL AI Validation Log

### A. AI Stream Pipeline Corrections (>= 2 Verified)

| # | Stream Pipeline | AI-Generated Defect | Correction Applied | Verification Against Known Dataset |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `SalesAnalytics.monthlyRentPotentialByCity()` | AI used `forEach` mutating an external `HashMap` inside a parallel stream (`ConcurrentModificationException` / lost updates) and omitted `APPROVED` status filtering. | Replaced with pure `Collectors.groupingBy(p -> p.getCity().trim(), Collectors.summingDouble(Property::getMonthlyRent))` after filtering `APPROVED` and non-null cities. | `SalesAnalyticsTest.testStreamCollectorsAnalytics` verified Bangalore = `100,000.0`, Chennai = `40,000.0`, Mumbai (`DRAFT`) excluded. |
| 2 | `SalesAnalytics.joinedAvailableCities()` | AI mapped `Property::getCity` directly without `trim()`, `distinct()`, or `sorted()`, producing duplicate `"Chennai, Chennai"` entries on case/whitespace variants. | Added `filter(c -> c != null && !c.isBlank()).map(String::trim).distinct().sorted(String.CASE_INSENSITIVE_ORDER).collect(Collectors.joining(", "))`. | `SalesAnalyticsTest` verified exact output `"Bangalore, Chennai"`. |

### B. AI SQL Query Corrections (>= 2 Verified)

| # | SQL Report / Query | AI-Generated Defect | Correction Applied | Verification Against Seed Dataset |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `reports.sql` — Property Engagement (Report 4) | AI used `INNER JOIN` on both `favourites` and `enquiries` and `COUNT(*)`, causing Cartesian multiplication and dropping properties that had enquiries but 0 favourites. | Switched to `LEFT JOIN favourites` + `LEFT JOIN enquiries` with `COUNT(DISTINCT f.user_id)` and `COUNT(DISTINCT e.id)`. | Verified exact counts: Property 103 has 1 shortlist + 1 enquiry (no inflated product). |
| 2 | `reports.sql` — City Inventory (Report 1) | AI placed aggregate filter `COUNT(p.id) >= 2` inside the `WHERE` clause instead of `HAVING`, causing SQL syntax error `Invalid use of group function`. | Moved `status = 'APPROVED'` to `WHERE` (row-level filter) and `COUNT(p.id) >= 2` to `HAVING` (post-aggregation filter). | Verified valid MySQL 8 execution grouping Bangalore, Chennai, Hyderabad, Mumbai, Pune. |
