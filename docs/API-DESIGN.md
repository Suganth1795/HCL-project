# REST API Design Table

**Project**: JFS-16 Real Estate Listing and Rental Management System  
**Deliverable**: Day 27 — REST Design Principles  
**Base URL**: `/api/v1` | **Content Negotiation**: `application/json`, `application/xml`

---

| Resource | HTTP Method | Endpoint URL | Request Body | Response Body | Status Codes |
| :--- | :---: | :--- | :--- | :--- | :--- |
| **Properties** | `GET` | `/api/v1/properties` | — (optional `?city=...&maxRent=...`) | `List<PropertyResponse>` | `200 OK` |
| **Property** | `GET` | `/api/v1/properties/{id}` | — | `PropertyResponse` | `200 OK`, `404 Not Found` |
| **Property** | `POST` | `/api/v1/properties` | `PropertyRequest` | `PropertyResponse` + `Location` header | `201 Created`, `400 Bad Request` |
| **Property** | `PUT` | `/api/v1/properties/{id}` | `PropertyRequest` | `PropertyResponse` | `200 OK`, `400 Bad Request`, `404 Not Found` |
| **Property** | `PATCH` | `/api/v1/properties/{id}` | `PropertyPatchRequest` (partial fields) | `PropertyResponse` | `200 OK`, `404 Not Found` |
| **Property** | `DELETE` | `/api/v1/properties/{id}` | — | — | `204 No Content`, `404 Not Found` |
| **Enquiries** *(Nested)* | `GET` | `/api/v1/properties/{id}/enquiries` | — | `List<EnquiryResponse>` | `200 OK`, `404 Not Found` |
| **Enquiries** *(Nested)* | `POST` | `/api/v1/properties/{id}/enquiries` | `EnquiryRequest` | `EnquiryResponse` + `Location` header | `201 Created`, `400 Bad Request`, `404 Not Found` |
| **Leases** | `POST` | `/api/v1/leases` | `LeaseRequest` | `LeaseResponse` + `Location` header | `201 Created`, `409 Conflict` |
| **Rent Dues** | `POST` | `/api/v1/rent-dues/{id}/pay` | `PaymentRequest` | `RentDueResponse` | `200 OK`, `404 Not Found`, `409 Conflict` |
