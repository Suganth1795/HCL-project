-- ============================================================================
-- Day 20: 5 Business Reports with JOIN + GROUP BY / HAVING
-- JFS-16 Real Estate Listing & Rental Management System
-- ============================================================================

USE realestate_db;

-- Report 1 (FR3): City-wise approved inventory & rent summary (cities with >= 2 listings)
SELECT p.city,
       COUNT(p.id) AS approved_count,
       MIN(p.monthly_rent) AS min_rent,
       MAX(p.monthly_rent) AS max_rent,
       ROUND(AVG(p.monthly_rent), 2) AS avg_rent
FROM properties p
WHERE p.status = 'APPROVED'
GROUP BY p.city
HAVING COUNT(p.id) >= 2
ORDER BY avg_rent DESC;

-- Report 2 (FR1 & FR6): Owner rental revenue report from active leases
SELECT u.id AS owner_id,
       CONCAT(u.first_name, ' ', u.last_name) AS owner_name,
       COUNT(l.id) AS active_leases,
       SUM(l.monthly_rent) AS total_monthly_rent_income
FROM users u
INNER JOIN leases l ON u.id = l.owner_id
WHERE l.status = 'ACTIVE'
GROUP BY u.id, u.first_name, u.last_name
HAVING SUM(l.monthly_rent) >= 20000.00
ORDER BY total_monthly_rent_income DESC;

-- Report 3 (FR7 & FR8): Tenant rent collection & overdue summary
SELECT u.id AS tenant_id,
       CONCAT(u.first_name, ' ', u.last_name) AS tenant_name,
       COUNT(rd.id) AS total_installments,
       SUM(CASE WHEN rd.status = 'PAID' THEN rd.amount_due ELSE 0 END) AS total_paid,
       SUM(CASE WHEN rd.status = 'OVERDUE' THEN rd.amount_due ELSE 0 END) AS total_overdue
FROM users u
INNER JOIN rent_dues rd ON u.id = rd.tenant_id
GROUP BY u.id, u.first_name, u.last_name
HAVING COUNT(rd.id) >= 1
ORDER BY total_overdue DESC, total_paid DESC;

-- Report 4 (FR4 & FR5): Property engagement (favourites + enquiries count)
SELECT p.id AS property_id,
       p.title,
       p.city,
       COUNT(DISTINCT f.user_id) AS shortlist_count,
       COUNT(DISTINCT e.id) AS enquiry_count
FROM properties p
LEFT JOIN favourites f ON p.id = f.property_id
LEFT JOIN enquiries e ON p.id = e.property_id
GROUP BY p.id, p.title, p.city
HAVING (COUNT(DISTINCT f.user_id) + COUNT(DISTINCT e.id)) > 0
ORDER BY shortlist_count DESC, enquiry_count DESC;

-- Report 5 (FR7): Monthly billed vs collected revenue by due month
SELECT DATE_FORMAT(rd.due_date, '%Y-%m') AS billing_month,
       COUNT(rd.id) AS total_dues,
       SUM(rd.amount_due) AS total_billed,
       COALESCE(SUM(pay.amount_paid), 0.00) AS total_collected
FROM rent_dues rd
LEFT JOIN payments pay ON rd.id = pay.rent_due_id
GROUP BY DATE_FORMAT(rd.due_date, '%Y-%m')
HAVING SUM(rd.amount_due) > 0
ORDER BY billing_month ASC;
