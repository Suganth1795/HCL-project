-- ============================================================================
-- Day 21: Views, Indexing & Business-Rule Constraints + EXPLAIN
-- JFS-16 Real Estate Listing & Rental Management System
-- ============================================================================

USE realestate_db;

-- 1. Business-Rule CHECK Constraints
ALTER TABLE properties
    ADD CONSTRAINT chk_prop_rent_bounds CHECK (monthly_rent BETWEEN 1000.00 AND 1000000.00),
    ADD CONSTRAINT chk_prop_deposit_rule CHECK (deposit_amount >= monthly_rent),
    ADD CONSTRAINT chk_prop_bhk_bounds CHECK (bhk BETWEEN 1 AND 10);

ALTER TABLE leases
    ADD CONSTRAINT chk_lease_dates CHECK (end_date > start_date),
    ADD CONSTRAINT chk_lease_rent_positive CHECK (monthly_rent > 0);

ALTER TABLE rent_dues
    ADD CONSTRAINT chk_due_amount_positive CHECK (amount_due > 0);

-- 2. Two Justified Indexes
-- Index 1: Composite index for FR3 dynamic seeker search (status + city + monthly_rent)
CREATE INDEX idx_properties_search ON properties (status, city, monthly_rent);

-- Index 2: Composite index for FR7 overdue rent batch job (status + due_date)
CREATE INDEX idx_rent_dues_status_date ON rent_dues (status, due_date);

-- EXPLAIN verification for Index 1 & Index 2:
EXPLAIN SELECT id, title, monthly_rent FROM properties WHERE status = 'APPROVED' AND city = 'Bangalore' AND monthly_rent <= 50000.00;
EXPLAIN SELECT id, lease_id, tenant_id, amount_due FROM rent_dues WHERE status = 'PENDING' AND due_date < '2026-05-01';

-- 3. Reporting View: Active Lease & Rent Collection Summary
CREATE OR REPLACE VIEW v_active_lease_rent_summary AS
SELECT l.id AS lease_id,
       p.id AS property_id,
       p.title AS property_title,
       p.city,
       CONCAT(t.first_name, ' ', t.last_name) AS tenant_name,
       l.monthly_rent,
       COUNT(rd.id) AS installments_generated,
       SUM(CASE WHEN rd.status = 'PAID' THEN 1 ELSE 0 END) AS installments_paid,
       SUM(CASE WHEN rd.status = 'OVERDUE' THEN 1 ELSE 0 END) AS installments_overdue
FROM leases l
INNER JOIN properties p ON l.property_id = p.id
INNER JOIN users t ON l.tenant_id = t.id
LEFT JOIN rent_dues rd ON l.id = rd.lease_id
WHERE l.status = 'ACTIVE'
GROUP BY l.id, p.id, p.title, p.city, t.first_name, t.last_name, l.monthly_rent;

-- 4. Failing-Insert Constraint Tests (Expected to FAIL with constraint violation when run):
-- Test A (Violates chk_prop_rent_bounds):
-- INSERT INTO properties (owner_id, title, property_type, city, locality, bhk, monthly_rent, deposit_amount, status)
-- VALUES (2, 'Invalid Cheap Room', 'PG', 'Chennai', 'OMR', 1, 500.00, 1000.00, 'DRAFT');
-- Test B (Violates chk_prop_deposit_rule: deposit < monthly_rent):
-- INSERT INTO properties (owner_id, title, property_type, city, locality, bhk, monthly_rent, deposit_amount, status)
-- VALUES (2, 'Invalid Deposit Flat', 'APARTMENT', 'Chennai', 'OMR', 2, 25000.00, 10000.00, 'DRAFT');
-- Test C (Violates chk_lease_dates: end_date <= start_date):
-- INSERT INTO leases (property_id, tenant_id, owner_id, start_date, end_date, monthly_rent, deposit_amount, status)
-- VALUES (104, 13, 4, '2026-06-01', '2026-05-01', 38000.00, 76000.00, 'ACTIVE');
