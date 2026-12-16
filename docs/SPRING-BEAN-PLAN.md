# Spring Core Bean & Dependency Injection Plan

**Project**: JFS-16 Real Estate Listing and Rental Management System  
**Deliverable**: Day 25 — Spring Core Concepts

---

## 1. Bean Inventory & Injection Strategy

All domain beans use **Constructor Injection** exclusively (enabling immutability, null-safety, and effortless unit testing without reflection).

| Bean Name | Stereotype | Scope | Dependencies Injected | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `propertyRepository` | `@Repository` | `singleton` | — | Thread-safe in-memory / JPA property persistence. |
| `enquiryRepository` | `@Repository` | `singleton` | — | Stores property enquiries keyed by property ID. |
| `citySearchStrategy` | `@Component` (`@Primary`) | `singleton` | — | Default city-based property filtering strategy. |
| `priceRangeSearchStrategy` | `@Component` (`@Qualifier("priceRange")`) | `singleton` | — | Budget range property filtering strategy. |
| `propertyApiService` | `@Service` | `singleton` | `PropertyRepository`, `EnquiryRepository`, `PlatformProperties` | Core FR1–FR5 business orchestration. |
| `emailNotificationSender` | `@Component` (`@Primary`) | `singleton` | — | Primary email notification channel. |
| `smsNotificationSender` | `@Component` (`@Qualifier("sms")`) | `prototype` | — | Per-request SMS dispatch prototype bean. |
| `propertyController` | `@RestController` | `singleton` | `PropertyApiService` | RESTful HTTP interface for `/api/v1/properties`. |
