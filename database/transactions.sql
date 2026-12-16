-- ============================================================================
-- Day 22: ACID Transactions, Pessimistic Locking & Rollback Demo
-- JFS-16 Real Estate Listing & Rental Management System
-- ============================================================================

USE realestate_db;

-- ============================================================================
-- Scenario A: Concurrency-Safe Lease Creation (Prevents Double-Booking)
-- Uses SELECT ... FOR UPDATE to lock the target property row across sessions
-- ============================================================================
START TRANSACTION;

-- 1. Lock property 104 so a concurrent session cannot lease it simultaneously
SELECT id, owner_id, monthly_rent, deposit_amount, status
FROM properties
WHERE id = 104
FOR UPDATE;

-- 2. Insert binding lease agreement (only valid when status = 'APPROVED')
INSERT INTO leases (property_id, tenant_id, owner_id, start_date, end_date, monthly_rent, deposit_amount, status)
VALUES (104, 13, 4, '2026-05-01', '2027-04-30', 38000.00, 76000.00, 'ACTIVE');

-- 3. Transition property status to RENTED atomically
UPDATE properties
SET status = 'RENTED'
WHERE id = 104 AND status = 'APPROVED';

COMMIT;

-- ============================================================================
-- Scenario B: Atomic Rent Payment + Forced Failure Rollback Demonstration
-- Ensures payments and rent_dues never diverge on partial failure
-- ============================================================================
START TRANSACTION;

SELECT id, status, amount_due
FROM rent_dues
WHERE id = 1004
FOR UPDATE;

UPDATE rent_dues
SET status = 'PAID'
WHERE id = 1004 AND status = 'PENDING';

SAVEPOINT before_payment_insert;

-- Simulate duplicate/failing payment reference causing rollback
-- INSERT INTO payments (rent_due_id, tenant_id, amount_paid, payment_reference)
-- VALUES (1004, 7, 45000.00, 'UPI-20260105-001'); -- Duplicate reference triggers error

-- Rollback leaves rent_dues.id = 1004 cleanly in 'PENDING' state
ROLLBACK;
