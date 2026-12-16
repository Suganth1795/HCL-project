# Relational Database Design, 3NF Normalisation & ER Diagram

**Project**: JFS-16 Real Estate Listing and Rental Management System  
**Deliverable**: Day 18 — Relational Database Concepts  
**Target RDBMS**: MySQL 8.0+

---

## 1. Normalisation Worksheet (1NF → 2NF → 3NF)

### Unnormalised Form (UNF)
Initial flat property-lease sheet:
`ListingSheet(property_id, title, city, locality, owner_name, owner_email, tenant_name, tenant_email, lease_start, lease_end, monthly_rent, due_dates_csv, payment_refs_csv)`

### First Normal Form (1NF)
- **Eliminated repeating groups**: Split multi-valued `due_dates_csv` and `payment_refs_csv` into atomic rows in `rent_dues` and `payments`.
- **Defined atomic columns & primary keys** for every relation.

### Second Normal Form (2NF)
- **Eliminated partial dependencies**: Every non-key attribute depends on the full primary key:
  - Extracted `users(id, first_name, last_name, email, phone, role)` so owner/tenant details do not repeat per property or lease.
  - Extracted `properties(id, owner_id, title, description, property_type, city, locality, bhk, monthly_rent, deposit_amount, status)`.

### Third Normal Form (3NF)
- **Eliminated transitive dependencies**:
  - `leases(id, property_id, tenant_id, owner_id, start_date, end_date, monthly_rent, deposit_amount, status)` stores snapshot contract rent separately from `properties.monthly_rent` (no transitive dependency on `property_id` for historical contracts).
  - `rent_dues(id, lease_id, tenant_id, installment_number, due_date, amount_due, status)` depends solely on `id` (and unique `(lease_id, installment_number)`).
  - `favourites(user_id, property_id, created_at)` resolves the M:N Seeker ↔ Property relationship via a composite-key junction table.

---

## 2. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    USERS ||--o{ PROPERTIES : "owns (1:N)"
    USERS ||--o{ FAVOURITES : "shortlists (1:N)"
    PROPERTIES ||--o{ FAVOURITES : "shortlisted_in (1:N)"
    PROPERTIES ||--o{ ENQUIRIES : "receives (1:N)"
    USERS ||--o{ ENQUIRIES : "sends (1:N)"
    PROPERTIES ||--o{ SITE_VISITS : "schedules (1:N)"
    USERS ||--o{ SITE_VISITS : "requests (1:N)"
    PROPERTIES ||--o{ LEASES : "leased_via (1:N)"
    USERS ||--o{ LEASES : "rents_as_tenant (1:N)"
    LEASES ||--o{ RENT_DUES : "generates (1:N)"
    RENT_DUES ||--o| PAYMENTS : "settled_by (1:0..1)"
```

---

## 3. Core DB Entities & Justified Keys

| Table | Primary Key | Foreign Keys | Cardinality & Justification |
| :--- | :--- | :--- | :--- |
| `users` | `id` (BIGINT AI) | — | Unique `email` candidate key; stores `ADMIN`, `OWNER`, `SEEKER`, `TENANT`. |
| `properties` | `id` (BIGINT AI) | `owner_id → users(id)` | 1 Owner owns 0..N Properties. |
| `favourites` | `(user_id, property_id)` | `user_id → users(id)`, `property_id → properties(id)` | M:N junction table preventing duplicate shortlists. |
| `enquiries` | `id` (BIGINT AI) | `property_id → properties(id)`, `seeker_id → users(id)` | 1 Property has 0..N Enquiries from Seekers. |
| `site_visits` | `id` (BIGINT AI) | `property_id → properties(id)`, `seeker_id → users(id)` | 1 Property has 0..N Site Visit requests. |
| `leases` | `id` (BIGINT AI) | `property_id → properties(id)`, `tenant_id → users(id)`, `owner_id → users(id)` | 1 Property has 0..N historical Leases (at most 1 `ACTIVE`). |
| `rent_dues` | `id` (BIGINT AI) | `lease_id → leases(id)`, `tenant_id → users(id)` | 1 Lease generates 1..N monthly RentDue installments. |
| `payments` | `id` (BIGINT AI) | `rent_due_id → rent_dues(id)`, `tenant_id → users(id)` | 1 RentDue is settled by 0..1 Payment (`UNIQUE rent_due_id`). |
