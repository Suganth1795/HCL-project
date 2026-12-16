-- ============================================================================
-- Day 19: Seed Data (>= 20 rows per main table)
-- JFS-16 Real Estate Listing & Rental Management System
-- ============================================================================

USE realestate_db;

-- 1. Seed 20 Users (Admins, Owners, Seekers, Tenants)
INSERT INTO users (id, first_name, last_name, email, phone, role) VALUES
(1, 'Arjun', 'Mehta', 'arjun.admin@realestate.in', '9800000001', 'ADMIN'),
(2, 'Rajesh', 'Kumar', 'rajesh.owner@realestate.in', '9800000002', 'OWNER'),
(3, 'Kavita', 'Reddy', 'kavita.owner@realestate.in', '9800000003', 'OWNER'),
(4, 'Suresh', 'Nair', 'suresh.owner@realestate.in', '9800000004', 'OWNER'),
(5, 'Deepak', 'Sharma', 'deepak.owner@realestate.in', '9800000005', 'OWNER'),
(6, 'Meera', 'Iyer', 'meera.owner@realestate.in', '9800000006', 'OWNER'),
(7, 'Ananya', 'Rao', 'ananya.tenant@realestate.in', '9800000007', 'TENANT'),
(8, 'Vikram', 'Singh', 'vikram.tenant@realestate.in', '9800000008', 'TENANT'),
(9, 'Priya', 'Menon', 'priya.tenant@realestate.in', '9800000009', 'TENANT'),
(10, 'Rohan', 'Das', 'rohan.tenant@realestate.in', '9800000010', 'TENANT'),
(11, 'Sneha', 'Patel', 'sneha.tenant@realestate.in', '9800000011', 'TENANT'),
(12, 'Karthik', 'Subramanian', 'karthik.tenant@realestate.in', '9800000012', 'TENANT'),
(13, 'Neha', 'Kapoor', 'neha.seeker@realestate.in', '9800000013', 'SEEKER'),
(14, 'Amit', 'Verma', 'amit.seeker@realestate.in', '9800000014', 'SEEKER'),
(15, 'Pooja', 'Joshi', 'pooja.seeker@realestate.in', '9800000015', 'SEEKER'),
(16, 'Siddharth', 'Malhotra', 'sid.seeker@realestate.in', '9800000016', 'SEEKER'),
(17, 'Divya', 'Krishnan', 'divya.seeker@realestate.in', '9800000017', 'SEEKER'),
(18, 'Nikhil', 'Bansal', 'nikhil.seeker@realestate.in', '9800000018', 'SEEKER'),
(19, 'Shruti', 'Desai', 'shruti.seeker@realestate.in', '9800000019', 'SEEKER'),
(20, 'Varun', 'Agarwal', 'varun.seeker@realestate.in', '9800000020', 'SEEKER');

-- 2. Seed 20 Properties across Indian Metropolitan Cities
INSERT INTO properties (id, owner_id, title, description, property_type, city, locality, bhk, monthly_rent, deposit_amount, status) VALUES
(101, 2, 'Marina Bay Sea View', 'Luxury 3BHK beachfront apartment', 'APARTMENT', 'Chennai', 'Besant Nagar', 3, 45000.00, 90000.00, 'RENTED'),
(102, 3, 'Prestige Tech Park Studio', 'Modern compact studio near IT corridor', 'STUDIO', 'Bangalore', 'Whitefield', 1, 18000.00, 36000.00, 'RENTED'),
(103, 2, 'Greenwood Gated Villa', 'Spacious 4BHK villa with private lawn', 'VILLA', 'Bangalore', 'Indiranagar', 4, 85000.00, 170000.00, 'APPROVED'),
(104, 4, 'Sea Breeze Beachfront Flat', 'Sunlit 2BHK flat facing Bay of Bengal', 'APARTMENT', 'Chennai', 'ECR', 2, 38000.00, 76000.00, 'APPROVED'),
(105, 3, 'Cyber Towers Executive Flat', 'Executive 2BHK near HITEC City', 'APARTMENT', 'Hyderabad', 'Gachibowli', 2, 28000.00, 56000.00, 'RENTED'),
(106, 5, 'Hiranandani Powai Heights', 'Premium 3BHK flat in upscale township', 'APARTMENT', 'Mumbai', 'Powai', 3, 75000.00, 150000.00, 'APPROVED'),
(107, 5, 'DLF Phase 5 Sky Villa', 'Exclusive 4BHK duplex villa', 'VILLA', 'Gurgaon', 'DLF Phase 5', 4, 110000.00, 220000.00, 'APPROVED'),
(108, 6, 'Koregaon Park Green Retreat', 'Charming 2BHK surrounded by foliage', 'APARTMENT', 'Pune', 'Koregaon Park', 2, 32000.00, 64000.00, 'RENTED'),
(109, 4, 'Jubilee Hills Panoramic Villa', 'Ultra-luxury 4BHK residence with pool', 'VILLA', 'Hyderabad', 'Jubilee Hills', 4, 125000.00, 250000.00, 'APPROVED'),
(110, 6, 'Bandra West Heritage Flat', 'Boutique 2BHK apartment near Bandstand', 'APARTMENT', 'Mumbai', 'Bandra West', 2, 65000.00, 130000.00, 'APPROVED'),
(111, 2, 'Sobha Silicon Oasis', 'Brand new 3BHK smart apartment', 'APARTMENT', 'Bangalore', 'Electronic City', 3, 42000.00, 84000.00, 'PENDING_REVIEW'),
(112, 3, 'Phoenix One Bangalore West', 'Luxury 3BHK high-rise apartment', 'APARTMENT', 'Bangalore', 'Rajajinagar', 3, 58000.00, 116000.00, 'DRAFT'),
(113, 4, 'Adyar Banyan Court', 'Quiet 2BHK near Adyar River', 'APARTMENT', 'Chennai', 'Adyar', 2, 30000.00, 60000.00, 'APPROVED'),
(114, 5, 'HSR Sector 2 Loft', 'Bright 1BHK loft for professionals', 'STUDIO', 'Bangalore', 'HSR Layout', 1, 22000.00, 44000.00, 'APPROVED'),
(115, 6, 'Baner Hills View 3BHK', 'Corner 3BHK with two balconies', 'APARTMENT', 'Pune', 'Baner', 3, 36000.00, 72000.00, 'RENTED'),
(116, 2, 'Kondapur IT Residency', 'Semi-furnished 2BHK near Botanical Garden', 'APARTMENT', 'Hyderabad', 'Kondapur', 2, 26000.00, 52000.00, 'APPROVED'),
(117, 3, 'Koramangala 4th Block House', 'Independent 3BHK house with terrace', 'INDEPENDENT_HOUSE', 'Bangalore', 'Koramangala', 3, 62000.00, 124000.00, 'APPROVED'),
(118, 4, 'OMR Tech Corridor PG', 'Single occupancy executive PG', 'PG', 'Chennai', 'OMR', 1, 14000.00, 28000.00, 'APPROVED'),
(119, 5, 'Andheri West Metro Flat', '2BHK walking distance to metro', 'APARTMENT', 'Mumbai', 'Andheri West', 2, 52000.00, 104000.00, 'PENDING_REVIEW'),
(120, 6, 'Viman Nagar Courtyard', 'Cozy 2BHK near Phoenix Marketcity', 'APARTMENT', 'Pune', 'Viman Nagar', 2, 29000.00, 58000.00, 'APPROVED');

-- 3. Seed Leases
INSERT INTO leases (id, property_id, tenant_id, owner_id, start_date, end_date, monthly_rent, deposit_amount, status) VALUES
(701, 101, 7, 2, '2026-01-01', '2026-12-31', 45000.00, 90000.00, 'ACTIVE'),
(702, 102, 8, 3, '2026-02-01', '2027-01-31', 18000.00, 36000.00, 'ACTIVE'),
(703, 105, 9, 3, '2026-03-01', '2027-02-28', 28000.00, 56000.00, 'ACTIVE'),
(704, 108, 10, 6, '2026-01-01', '2026-12-31', 32000.00, 64000.00, 'ACTIVE'),
(705, 115, 11, 6, '2026-04-01', '2027-03-31', 36000.00, 72000.00, 'ACTIVE'),
(706, 103, 12, 2, '2025-01-01', '2025-12-31', 80000.00, 160000.00, 'EXPIRED');

-- 4. Seed 20 Rent Dues
INSERT INTO rent_dues (id, lease_id, tenant_id, installment_number, due_date, amount_due, status) VALUES
(1001, 701, 7, 1, '2026-01-05', 45000.00, 'PAID'),
(1002, 701, 7, 2, '2026-02-05', 45000.00, 'PAID'),
(1003, 701, 7, 3, '2026-03-05', 45000.00, 'PAID'),
(1004, 701, 7, 4, '2026-04-05', 45000.00, 'PENDING'),
(1005, 702, 8, 1, '2026-02-05', 18000.00, 'PAID'),
(1006, 702, 8, 2, '2026-03-05', 18000.00, 'PAID'),
(1007, 702, 8, 3, '2026-04-05', 18000.00, 'OVERDUE'),
(1008, 702, 8, 4, '2026-05-05', 18000.00, 'PENDING'),
(1009, 703, 9, 1, '2026-03-05', 28000.00, 'PAID'),
(1010, 703, 9, 2, '2026-04-05', 28000.00, 'PAID'),
(1011, 703, 9, 3, '2026-05-05', 28000.00, 'PENDING'),
(1012, 703, 9, 4, '2026-06-05', 28000.00, 'PENDING'),
(1013, 704, 10, 1, '2026-01-05', 32000.00, 'PAID'),
(1014, 704, 10, 2, '2026-02-05', 32000.00, 'PAID'),
(1015, 704, 10, 3, '2026-03-05', 32000.00, 'OVERDUE'),
(1016, 704, 10, 4, '2026-04-05', 32000.00, 'PENDING'),
(1017, 705, 11, 1, '2026-04-05', 36000.00, 'PAID'),
(1018, 705, 11, 2, '2026-05-05', 36000.00, 'PENDING'),
(1019, 705, 11, 3, '2026-06-05', 36000.00, 'PENDING'),
(1020, 705, 11, 4, '2026-07-05', 36000.00, 'PENDING');

-- 5. Seed Payments, Favourites, Enquiries, Site Visits
INSERT INTO payments (rent_due_id, tenant_id, amount_paid, payment_reference) VALUES
(1001, 7, 45000.00, 'UPI-20260105-001'),
(1002, 7, 45000.00, 'UPI-20260205-002'),
(1003, 7, 45000.00, 'UPI-20260305-003'),
(1005, 8, 18000.00, 'NEFT-20260205-004'),
(1006, 8, 18000.00, 'NEFT-20260305-005'),
(1009, 9, 28000.00, 'UPI-20260305-006'),
(1010, 9, 28000.00, 'UPI-20260405-007'),
(1013, 10, 32000.00, 'IMPS-20260105-008'),
(1014, 10, 32000.00, 'IMPS-20260205-009'),
(1017, 11, 36000.00, 'UPI-20260405-010');

INSERT INTO favourites (user_id, property_id) VALUES
(13, 103), (13, 104), (14, 106), (15, 110), (16, 114), (17, 117);

INSERT INTO enquiries (property_id, seeker_id, message, owner_response, responded_at) VALUES
(103, 13, 'Is covered parking available for 2 cars?', 'Yes, 2 covered slots included.', NOW()),
(104, 14, 'Are pets allowed in this apartment?', NULL, NULL),
(106, 15, 'Is the society gym included in maintenance?', 'Yes, full clubhouse access included.', NOW());

INSERT INTO site_visits (property_id, seeker_id, preferred_datetime, status, owner_notes) VALUES
(103, 13, '2026-12-20 11:00:00', 'CONFIRMED', 'Gate pass issued at security.'),
(104, 14, '2026-12-21 15:30:00', 'REQUESTED', NULL);
