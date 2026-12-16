-- ============================================================================
-- Day 19: CRUD Operations & Filtering Queries
-- JFS-16 Real Estate Listing & Rental Management System
-- ============================================================================

USE realestate_db;

-- 1. SELECT with WHERE, IN, BETWEEN, LIKE, ORDER BY, LIMIT
SELECT id, title, city, locality, bhk, monthly_rent, status
FROM properties
WHERE status = 'APPROVED'
  AND city IN ('Bangalore', 'Chennai', 'Hyderabad')
  AND monthly_rent BETWEEN 20000.00 AND 70000.00
ORDER BY monthly_rent ASC
LIMIT 10;

-- 2. SELECT with LIKE pattern search
SELECT id, title, city, locality, monthly_rent
FROM properties
WHERE title LIKE '%Villa%' OR locality LIKE '%Nagar%';

-- 3. SELECT with IS NULL (unanswered enquiries)
SELECT id, property_id, seeker_id, message, created_at
FROM enquiries
WHERE owner_response IS NULL;

-- 4. Safe UPDATE with WHERE inside a transaction
START TRANSACTION;
UPDATE properties
SET status = 'APPROVED'
WHERE id = 111 AND status = 'PENDING_REVIEW';
COMMIT;

-- 5. Safe DELETE with WHERE inside a transaction (cleanup draft/test record)
START TRANSACTION;
INSERT INTO properties (owner_id, title, description, property_type, city, locality, bhk, monthly_rent, deposit_amount, status)
VALUES (2, 'Temp Draft Listing', 'To be deleted', 'STUDIO', 'Pune', 'Kothrud', 1, 12000.00, 24000.00, 'DRAFT');

DELETE FROM properties
WHERE title = 'Temp Draft Listing' AND status = 'DRAFT';
COMMIT;
