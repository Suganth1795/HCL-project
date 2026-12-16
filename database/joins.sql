-- ============================================================================
-- Day 20: Joins & Aggregations (INNER, LEFT, SELF, UNION)
-- JFS-16 Real Estate Listing & Rental Management System
-- ============================================================================

USE realestate_db;

-- 1. INNER JOIN: Active leases with property title, city, owner name, and tenant name
SELECT l.id AS lease_id,
       p.title AS property_title,
       p.city,
       CONCAT(o.first_name, ' ', o.last_name) AS owner_name,
       CONCAT(t.first_name, ' ', t.last_name) AS tenant_name,
       l.monthly_rent,
       l.status AS lease_status
FROM leases l
INNER JOIN properties p ON l.property_id = p.id
INNER JOIN users o ON l.owner_id = o.id
INNER JOIN users t ON l.tenant_id = t.id
WHERE l.status = 'ACTIVE';

-- 2. LEFT JOIN + IS NULL: Approved properties that have never had an enquiry
SELECT p.id, p.title, p.city, p.monthly_rent
FROM properties p
LEFT JOIN enquiries e ON p.id = e.property_id
WHERE p.status = 'APPROVED'
  AND e.id IS NULL;

-- 3. LEFT JOIN: Owners and their total property portfolio counts (including 0-property owners if any)
SELECT u.id AS owner_id,
       CONCAT(u.first_name, ' ', u.last_name) AS owner_name,
       COUNT(p.id) AS total_listings,
       COALESCE(AVG(p.monthly_rent), 0) AS avg_listed_rent
FROM users u
LEFT JOIN properties p ON u.id = p.owner_id
WHERE u.role = 'OWNER'
GROUP BY u.id, u.first_name, u.last_name;

-- 4. SELF JOIN: Pairs of properties in the same city with identical BHK
SELECT p1.id AS prop_a_id, p1.title AS prop_a,
       p2.id AS prop_b_id, p2.title AS prop_b,
       p1.city, p1.bhk
FROM properties p1
INNER JOIN properties p2
    ON p1.city = p2.city
   AND p1.bhk = p2.bhk
   AND p1.id < p2.id;
