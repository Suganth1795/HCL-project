# JFS-16: Real Estate Listing & Rental Management
## HCL Java Full Stack Engineer Trainee Capstone Project

### 1. Project Overview
The **Real Estate Listing & Rental Management System** is an enterprise-grade full-stack platform designed to manage the end-to-end lifecycle of property rentals. The application coordinates interactions across four distinct personas:
- **Property Owners / Agents**: Create and manage listings, coordinate site visits, answer prospective inquiries, and formulate digital rental lease contracts.
- **Property Seekers**: Discover verified homes via dynamic multi-criteria search, shortlist favorite listings, schedule site visits, and inquire directly with owners.
- **Platform Administrators**: Moderate listing submissions via a FIFO approval queue to maintain platform integrity and quality standards.
- **Tenants**: Access binding lease terms, review automated monthly rent dues, and track payment receipts.

---

### 2. Functional Requirements (FR1 to FR8)
1. **FR1**: Owner can create, edit, and deactivate property listings.
2. **FR2**: Admin can review, approve, or reject property listings.
3. **FR3**: Seeker can search and filter properties by city, locality, price range, BHK, property type, and furnishing.
4. **FR4**: Seeker can shortlist and favorite properties.
5. **FR5**: Seeker can request site visits and send inquiries; Owner can respond and manage them.
6. **FR6**: Owner can create and manage rental leases for tenants.
7. **FR7**: System automatically generates and manages monthly rent due schedules.
8. **FR8**: Tenant can view current lease agreements, rent dues, and payment transaction history.

---

### 3. Agile Specifications & Backlog
- Detailed User Stories (`US-01` through `US-08`), Story Point estimations (Fibonacci scale), Acceptance Criteria (Given-When-Then), Definition of Ready (DoR), and Definition of Done (DoD) are documented in:
  - **[docs/USER-STORIES.md](docs/USER-STORIES.md)**

---

### 3B. System Architecture, Workflow & ER Diagrams

#### 1. Layered System Architecture
```mermaid
flowchart TB
    subgraph Clients["Client & Presentation Layer"]
        CLI["ConsoleMenuApp (CLI FR1-FR8)"]
        REST["REST Clients / Postman"]
    end

    subgraph Web["Spring Boot 3.3.5 REST API Layer"]
        CTRL["PropertyController (/api/v1/properties, /enquiries)"]
        DTO["DTO Records + JSON/XML Negotiation"]
        CFG["PlatformProperties (@ConfigurationProperties)"]
    end

    subgraph Service["Business & Domain Service Layer"]
        LS["ListingServiceImpl (FR1-FR6)"]
        RS["RentServiceImpl (FR7-FR8)"]
        AQ["ApprovalQueueService (FIFO Queue)"]
        FE["FilterEngine & SearchStrategy (Lambdas)"]
        AN["SalesAnalytics (Streams) & PriceAggregator (CompletableFuture)"]
        BR["BusinessRuleEnforcer & Custom Exceptions"]
    end

    subgraph Data["Persistence & Database Layer"]
        REPO["CrudRepository & InMemoryGenericRepository (ConcurrentHashMap)"]
        CSV["CsvSeedLoader (properties.csv)"]
        DB[("MySQL 8 / H2 Schema (8 Tables, Views, Indexes, ACID)")]
    end

    CLI --> LS
    CLI --> RS
    REST --> CTRL
    CTRL --> DTO
    CTRL --> CFG
    CTRL --> LS
    LS --> AQ
    LS --> FE
    LS --> BR
    LS --> REPO
    RS --> REPO
    LS --> AN
    CSV --> REPO
    REPO -. "DDL & SQL Reports" .-> DB
```

#### 2. End-to-End Business Workflow (FR1 to FR8)
```mermaid
flowchart LR
    A["Owner Creates Listing (FR1: DRAFT)"] --> B["Validation & Business Rules"]
    B --> C["Pending Review Queue (FR2: FIFO)"]
    C --> D{"Admin Decision"}
    D -- "Reject" --> E["REJECTED (Feedback to Owner)"]
    D -- "Approve" --> F["APPROVED (Live in Catalog)"]
    F --> G["Seeker Searches & Filters (FR3)"]
    G --> H["Shortlist Favourites (FR4) & Send Enquiry / Visit (FR5)"]
    H --> I["Owner Creates Digital Lease (FR6)"]
    I --> J["Property Status -> RENTED"]
    J --> K["Rent Engine Generates 12 Monthly Dues (FR7)"]
    K --> L["Tenant Views Dues & Pays Rent (FR8: PAID)"]
```

#### 3. Entity-Relationship (ER) Diagram (3NF)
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

    USERS {
        bigint id PK
        string email UK
        string role
    }
    PROPERTIES {
        bigint id PK
        bigint owner_id FK
        string city
        decimal monthly_rent
        string status
    }
    LEASES {
        bigint id PK
        bigint property_id FK
        bigint tenant_id FK
        date start_date
        date end_date
        string status
    }
    RENT_DUES {
        bigint id PK
        bigint lease_id FK
        int installment_number
        date due_date
        decimal amount_due
        string status
    }
    PAYMENTS {
        bigint id PK
        bigint rent_due_id FK
        string payment_reference UK
        decimal amount_paid
    }
```

#### 4. Core Domain & Repository Class Diagram
```mermaid
classDiagram
    class BaseEntity {
        <<abstract>>
        -Long id
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
    }
    class Property {
        -Long ownerId
        -String title
        -String city
        -double monthlyRent
        -String status
        +compareTo(Property) int
    }
    class User {
        -String email
        -String role
        -Set~Role~ roles
        +hasAccess(Role) boolean
    }
    class Lease {
        -Long propertyId
        -Long tenantId
        -LocalDate startDate
        -LocalDate endDate
        +getDurationInMonths() int
    }
    class RentDue {
        -Long leaseId
        -int installmentNumber
        -LocalDate dueDate
        -double amountDue
        -String status
    }
    class CrudRepository~T, ID~ {
        <<interface>>
        +save(T) T
        +findById(ID) Optional~T~
        +findAll() List~T~
        +deleteById(ID) boolean
    }
    class SearchStrategy {
        <<interface>>
        +matches(Property, SearchCriteria) boolean
    }

    BaseEntity <|-- Property
    BaseEntity <|-- User
    BaseEntity <|-- Lease
    BaseEntity <|-- RentDue
    CrudRepository <|.. InMemoryPropertyRepository
    CrudRepository <|.. InMemoryUserRepository
    CrudRepository <|.. InMemoryRentDueRepository
    SearchStrategy <|.. CitySearchStrategy
    SearchStrategy <|.. PriceRangeSearchStrategy
```

#### 5. Runtime Sequence Diagram (Listing → Moderation → Lease → Rent Payment)
```mermaid
sequenceDiagram
    actor Owner
    actor Admin
    actor Tenant
    participant API as PropertyController / ConsoleMenu
    participant LS as ListingServiceImpl
    participant AQ as ApprovalQueueService
    participant RS as RentServiceImpl
    participant Repo as InMemoryRepository

    Owner->>API: Create Property (FR1)
    API->>LS: createListing(property)
    LS->>Repo: save(property [PENDING_REVIEW])
    LS->>AQ: enqueue(property)
    Admin->>LS: approveListing(id) (FR2)
    LS->>AQ: pollNext()
    LS-->>Owner: Status = APPROVED
    Owner->>LS: createLease(lease, owner) (FR6)
    LS-->>Tenant: Status = RENTED, Lease = ACTIVE
    LS->>RS: generateMonthlySchedule(lease) (FR7)
    RS->>Repo: save(12 RentDue entries)
    Tenant->>RS: payRent(dueId, tenantId, ref) (FR8)
    RS-->>Tenant: Status = PAID + Receipt
```

#### 6. Project & Package Structure
```text
HCL-project/
├── pom.xml                                  # Core Java 21 + JUnit 5 Maven build
├── AI-USAGE.md                              # AI review findings (Core Java, Streams, SQL)
├── README.md                                # Master documentation & Daily Work Log
├── docs/
│   ├── USER-STORIES.md                      # Agile US-01..US-08, Story Points, DoR/DoD
│   ├── MEMORY-ANALYSIS.md                   # JVM Heap/Stack diagram & memory pitfalls
│   ├── DATABASE-DESIGN.md                   # 1NF->3NF normalisation & ER diagram
│   ├── SPRING-BEAN-PLAN.md                  # Spring Core bean & DI architecture
│   ├── API-DESIGN.md                        # RESTful /api/v1 endpoint specification
│   └── postman_collection.json              # Postman collection (CRUD, PATCH, nested)
├── database/
│   ├── schema.sql                           # MySQL 8 DDL (8 normalized tables)
│   ├── seed.sql                             # 20+ rows per main table
│   ├── queries.sql                          # Filtered SELECT, transactional UPDATE/DELETE
│   ├── joins.sql                            # INNER, LEFT, SELF joins
│   ├── reports.sql                          # 5 FR business reports (GROUP BY / HAVING)
│   ├── constraints.sql                      # CHECK constraints, 2 indexes + EXPLAIN, View
│   └── transactions.sql                     # SELECT ... FOR UPDATE & ROLLBACK demo
├── src/
│   ├── main/java/com/hcl/realestate/core/
│   │   ├── app/ConsoleMenuApp.java          # Interactive CLI (FR1-FR8)
│   │   ├── model/                           # BaseEntity, Property, User, Lease, RentDue, Records
│   │   ├── repository/                      # CrudRepository<T,ID> & InMemory*Repositories
│   │   ├── service/                         # ListingServiceImpl, RentServiceImpl, ApprovalQueueService
│   │   ├── strategy/                        # SearchStrategy, CitySearchStrategy, PriceRangeSearchStrategy
│   │   ├── functional/FilterEngine.java     # Predicate, Function, Consumer, Supplier, Lambdas
│   │   ├── analytics/SalesAnalytics.java    # Pure Java Streams + Collectors reports
│   │   ├── concurrency/PriceAggregator.java # CompletableFuture.allOf + exceptionally
│   │   ├── modern/ModernJavaLab.java        # Sealed types, switch expressions, text blocks
│   │   ├── exception/ & validation/         # Custom exceptions & BusinessRuleEnforcer
│   │   ├── io/CsvSeedLoader.java            # Try-with-resources CSV loader
│   │   └── util/                            # Constants, SampleArrayData, PropertyComparators, SubscriptionCalculator
│   ├── main/resources/data/properties.csv   # Seed CSV dataset
│   └── test/java/com/hcl/realestate/core/   # 75 JUnit 5 unit tests
└── backend/
    ├── pom.xml                              # Spring Boot 3.3.5 + Actuator + Validation + XML
    └── src/
        ├── main/java/com/hcl/realestate/api/
        │   ├── RealEstateApiApplication.java
        │   ├── config/PlatformProperties.java
        │   ├── dto/                         # PropertyRequest, PropertyPatchRequest, PropertyResponse, Enquiry*
        │   ├── service/PropertyApiService.java
        │   └── controller/PropertyController.java
        ├── main/resources/                  # application.yml, application-dev.yml, application-prod.yml
        └── test/java/com/hcl/realestate/api/# MockMvc REST & content-negotiation tests
```

---

### 4. Core Java Foundations (Tasks 1 to 10 Progression)

#### A. Global Constants (`Constants.java`)
Centralized definitions residing in `com.hcl.realestate.core.util.Constants`:
- **User Roles**: `ADMIN`, `OWNER`, `SEEKER`, `TENANT`.
- **Property Types**: `APARTMENT`, `INDEPENDENT_HOUSE`, `VILLA`, `STUDIO`, `PG`.
- **Listing Lifecycle Statuses**: `DRAFT`, `PENDING_REVIEW`, `APPROVED`, `REJECTED`, `DEACTIVATED`, `RENTED`.
- **Lease & Rent Statuses**: `ACTIVE`, `EXPIRED`, `TERMINATED`, `PENDING`, `PAID`, `OVERDUE`.
- **Business Limits**: Rent bounds (`INR 1,000` to `INR 1,000,000`), deposit multiplier, and billing due dates.
- **Calendar Arrays**: 7-day week schedule constants.

#### B. 1-Week Sample Transaction Data (`SampleArrayData.java`)
Demonstrates Java 1D and 2D arrays:
- `String[] DAYS`: 7 days of the week (Monday through Sunday).
- `double[] DAILY_COLLECTIONS`: Rent dues collected over the 7-day period.
- `int[] DAILY_VISIT_REQUESTS`: Site visit requests received each day.
- `String[][] WEEKLY_LISTINGS`: 2D tabular array modeling weekly property listing submissions with titles, cities, BHKs, rents, and statuses.
- **Algorithms**: Array traversal, sum calculation (`calculateTotalWeeklyCollections`), average computation (`calculateAverageDailyCollection`), and status filtering.

#### C. Interactive Console Application & Menu (`ConsoleMenuApp.java`)
Provides a menu-driven CLI interface with dedicated handlers for each Functional Requirement:
- `[1] FR1`: Owner Property Listing Management
- `[2] FR2`: Admin Listing Moderation (FIFO Queue Review)
- `[3] FR3`: Seeker Dynamic Property Search & Filter
- `[4] FR4`: Seeker Favourites & Shortlists
- `[5] FR5`: Site Visits & Inquiries
- `[6] FR6`: Lease Agreement Creation
- `[7] FR7`: Monthly Rent Due Generation Schedule
- `[8] FR8`: Tenant Portal (Lease, Dues & Receipts)
- `[9] DEMO`: View 1-Week Sample Transaction Data
- `[0]`: Exit System

#### D. Core Domain Models (`com.hcl.realestate.core.model`)
- **`Property`**: Represents real estate listings. Implements `Comparable<Property>` for natural ordering by `monthlyRent` ascending, full encapsulation, parameterized and default constructors, and equality by ID.
- **`User`**: Models platform participants across roles (`OWNER`, `SEEKER`, `TENANT`, `ADMIN`) with full profile encapsulation and `getFullName()` helper.
- **`Lease`**: Codifies binding tenancy contracts between Owner and Tenant with start and end dates (`java.time.LocalDate`), duration calculations via `java.time.Period`, monthly rent, and deposit tracking.

#### E. BaseEntity, Role Hierarchy & Strategy Pattern
- **`BaseEntity`**: Abstract domain base class providing unified identity (`Long id`) and automated auditing timestamps (`createdAt`, `updatedAt`), demonstrating Abstraction (A1-OOP-09) and Encapsulation (A1-OOP-02). Extended by `Property`, `User`, and `Lease`.
- **`Role` & `RoleHierarchy`**: Enum and RBAC authority engine defining hierarchical privileges:
  - `ROLE_ADMIN` (level 4) implies all lower roles (`ROLE_OWNER`, `ROLE_TENANT`, `ROLE_SEEKER`).
  - `ROLE_OWNER` (level 3) implies `ROLE_SEEKER`.
  - `ROLE_TENANT` (level 2) implies `ROLE_SEEKER`.
  - `ROLE_SEEKER` (level 1) base access.
- **`SearchStrategy`**: Pluggable interface demonstrating the Strategy Pattern (A1-DSG-06) and Open/Closed Principle (A1-DSG-02) with two concrete implementations:
  1. `CitySearchStrategy`: Case-insensitive property location matching.
  2. `PriceRangeSearchStrategy`: Dynamic budget filtering between minimum and maximum monthly rent bounds.
- **`SearchCriteria`**: Immutable Java 21 Record holding multi-attribute search parameters.

#### F. Custom Exceptions, Business Rule Enforcement & Error Recovery
- **Custom Checked Exception (`A1-EX-01`)**:
  - `ListingValidationException`: Thrown when a property violates financial or invariant rules (mandatory title/city, rent out of bounds, insufficient deposit).
- **Custom Unchecked Exceptions (`A1-EX-02`)**:
  - `PropertyNotFoundException`: Thrown when querying a non-existent property identifier.
  - `UnauthorizedAccessException`: Thrown when an unprivileged user attempts unauthorized mutation (IDOR protection).
  - `InvalidStateTransitionException`: Thrown on illegal finite state machine transitions (e.g. attempting to lease a `DRAFT` or already `RENTED` property).
- **Enforced Business Rules (`BusinessRuleEnforcer.java`)**:
  - **Rule 1 (Listing Invariants & Financials)**: Title & city non-blank, rent bounded to `[INR 1,000, INR 1,000,000]`, and deposit $\ge$ 2x monthly rent.
  - **Rule 2 (Ownership & State Machine)**: Only registered owner or Admin can modify a property; leases can only be formed on `APPROVED` properties.
- **Menu Error Recovery (`A1-EX-03`, `A1-EX-04`)**:
  - Implements multi-catch `catch (PropertyNotFoundException | UnauthorizedAccessException | InvalidStateTransitionException e)` and checked exception handlers in `ConsoleMenuApp`.
  - Try-with-resources (`try (Scanner scanner = new Scanner(System.in))`) guarantees automatic resource cleanup.
  - Interactive loop catches all domain errors, outputs diagnostic guidance, and resumes execution seamlessly without crashing.

#### G. Collections Framework (List, Set, Queue) & FR1–FR3 Implementation
- **`List` Collection (`A1-COL-01`)**:
  - `List<Property>` stores the active property catalog (`ListingServiceImpl.catalog`).
  - Search results returned dynamically as filtered `List<Property>` matching city and price range predicates.
  - Owner listings retrieved as `List<Property>` filtered by `ownerId`.
- **`Set` Collection (`A1-COL-02`)**:
  - `Set<Property>` manages seeker shortlists and favourites (`ListingServiceImpl.favourites`), naturally enforcing deduplication.
  - `Set<String>` retrieves sorted distinct cities (`TreeSet<>(String.CASE_INSENSITIVE_ORDER)`) with active approved listings.
- **`Queue` Collection (`A1-COL-04`)**:
  - `Queue<Property>` (`LinkedBlockingQueue`) in `ApprovalQueueService` powers the Administrator moderation workflow.
  - Submissions are queued in strict First-In-First-Out (FIFO) arrival order (`offer()`, `poll()`, `peek()`), ensuring older submissions are reviewed first.
- **Interactive FR1–FR3 Workflows in Console Application**:
  - **FR1 (Owner Management)**: Validates and creates listings, saves to catalog (`List`), and enqueues into review queue (`Queue`).
  - **FR2 (Admin Moderation)**: Displays FIFO queue depth, peeks oldest submission, and executes approval decision transitioning status to `APPROVED`.
  - **FR3 (Seeker Dynamic Search & Shortlists)**: Displays available cities (`Set`), executes multi-criteria search (`List`), and bookmarks preferred properties into deduplicated favourites (`Set`).

#### H. Maps, Comparators, Sorted Reports & FR4–FR6 Workflows
- **`Map` Collections (`A1-COL-03`)**:
  - `Map<String, List<Property>>`: City grouping structure (`TreeMap<>(String.CASE_INSENSITIVE_ORDER)`) categorizing properties by metropolitan location.
  - `Map<Long, Set<Property>>`: Seeker favorites mapped by user ID (FR4), guaranteeing unique shortlists per user.
  - `Map<Long, List<Enquiry>>`: Direct prospective messages mapped per property ID (FR5).
  - `Map<Long, List<VisitRequest>>`: Physical site visit appointments mapped per property ID (FR5).
  - `Map<Long, Lease>`: Binding digital tenancy agreements mapped per property ID (FR6).
- **Two Custom Comparators (`A1-COL-06`) (`PropertyComparators.java`)**:
  - **Comparator 1 (`BY_RENT_ASC` / `BY_RENT_DESC`)**: Evaluates natural budget pricing ascending or descending.
  - **Comparator 2 (`BY_CITY_THEN_RENT`)**: Multi-field chained Comparator sorting primarily by City name alphabetically, then by monthly rent ascending, and breaking ties by BHK descending.
- **Sorted City Report Generator**:
  - Groups verified active listings by city via `Map<String, List<Property>>`.
  - Sorts each city's properties using selected Comparator.
  - Calculates city and portfolio aggregates (listing count, average rent, min/max rent).
- **Interactive FR4–FR6 Workflows in Console Application**:
  - **FR4 (Seeker Shortlists)**: View and bookmark favorite homes indexed by Seeker ID (`Map`).
  - **FR5 (Site Visits & Inquiries)**: Send direct inquiries, receive owner replies, and schedule/confirm site visits (`Maps`).
  - **FR6 (Digital Lease Creation)**: Formulates binding lease contracts, checks ownership and state transitions, registers active lease in `Map<Long, Lease>`, and transitions property to `RENTED`.

#### I. Generic CRUD Repository Architecture, Reusable In-Memory Store & CSV Seed Loader
- **Generic CRUD Repository Contract (`A1-GEN-01`, `A1-GEN-02`) (`CrudRepository<T, ID>`)**:
  - Defines a standard generic repository interface parameterised by domain entity `<T>` and identifier `<ID>`.
  - Operations include `save(T entity)`, `findById(ID id)`, `findAll()`, `deleteById(ID id)`, `existsById(ID id)`, `count()`, and `deleteAll()`.
  - Leverages Java `Optional<T>` to provide null-safe single entity retrieval without risking `NullPointerException`.
- **Reusable In-Memory Repository Implementation (`InMemoryGenericRepository<T, ID>`)**:
  - Provides thread-safe, lock-free in-memory persistence powered by `ConcurrentHashMap<ID, T>`.
  - Employs functional lambda interfaces (`Function<T, ID> idExtractor`, `BiConsumer<T, ID> idSetter`, `Supplier<ID> idGenerator`) to manipulate entity identities generically across disparate models without reflection overhead.
  - Returns unmodifiable defensive copies on queries to guarantee data encapsulation and prevent outside state pollution.
- **Specialized Domain Repositories**:
  - `PropertyRepository` / `InMemoryPropertyRepository`: Extends generic CRUD with domain queries (`findByCity`, `findByOwnerId`, `findByStatus`, `findByPriceRange`).
  - `UserRepository` / `InMemoryUserRepository`: Extends generic CRUD with identity lookups (`findByEmail`, `findByRole`).
  - Automatically advances internal sequence IDs to prevent collisions when existing seed records are inserted.
- **CSV Seed Data & Modern Java I/O (`A1-IO-01..03`) (`CsvSeedLoader.java` & `properties.csv`)**:
  - `properties.csv` contains realistic seed listings across metropolitan hubs (Bangalore, Chennai, Mumbai, Hyderabad, Gurgaon, Pune) spanning property types and statuses.
  - `CsvSeedLoader` utilizes modern `try-with-resources` with `BufferedReader` and explicit UTF-8 character encoding.
  - Features robust row parsing, header autodetection and skipping, quotation trimming, and error tolerance that gracefully ignores malformed records without aborting execution.
  - Provides direct stream, classpath resource, and external file loading into any `PropertyRepository`.
- **Service & Console App Integration**:
  - `ListingServiceImpl` accepts `PropertyRepository` via constructor injection.
  - `ConsoleMenuApp` seeds initial catalog data directly from `/data/properties.csv` via `CsvSeedLoader` and reports repository statistics.

#### J. JVM Memory Architecture, Memory Pitfalls Review & Stack/Heap Execution Trace
- **Runtime Memory Structure (`A1-JVM-01`, `A1-JVM-02`)**:
  - Thread-private Stack: Frames for method invocations, Local Variable Arrays (primitives stored by value, references stored by 64-bit pointers), operand evaluation stack.
  - JVM-shared Heap: Young Generation (Eden space for initial `new` allocations, Survivor spaces S0/S1 for object tenuring), Old/Tenured Generation (long-lived services, in-memory repository hash maps), and String Constant Pool (interned literals).
  - Metaspace: Native memory storing class metadata, bytecode tables, and method definitions.
- **Five Critical Memory Pitfalls Analyzed & Remediated**:
  1. *Unclosed I/O Resources*: Addressed via modern `try-with-resources` (`AutoCloseable`) in `CsvSeedLoader.java` preventing OS file descriptor exhaustion.
  2. *Unbounded In-Memory Collections*: Addressed via encapsulation and explicit cleanup methods (`deleteById`, `deleteAll`) preventing heap bloat.
  3. *String Concatenation in Loops*: Addressed via upfront `StringBuilder` allocation in `generateSortedCityReport()` mitigating excessive Eden garbage churn.
  4. *Mutating Hash Keys*: Addressed via immutable ID-based `hashCode()` in `BaseEntity` and Java 21 `record`s for engagement entities.
  5. *Static ClassLoader References*: Addressed via constructor dependency injection instead of static singleton collections.
- **Detailed Stack & Heap Diagram for `ListingServiceImpl.createLease()`**:
  - Traces 6 execution phases: frame allocation, target lookup, ownership validation, active duplicate verification, atomic ID generation, heap graph mutation (`HashMap.put` and String pool reference swap to `"RENTED"`), and frame popping.
  - Complete technical documentation and visual ASCII diagrams recorded in [`docs/MEMORY-ANALYSIS.md`](docs/MEMORY-ANALYSIS.md).

---

### 4B. Modern Java, Database & Spring Boot Modules (Days 11 to 29)

#### K. AI-Assisted Core Java & FR7–FR8 Rent Engine (Days 11–12)
- Added `RentDue`, `RentDueRepository`, `InMemoryRentDueRepository`, and `RentServiceImpl` implementing **FR7** (monthly rent schedule generation + overdue detection) and **FR8** (tenant portal rent payment + receipt history).
- Wired FR7 and FR8 into `ConsoleMenuApp` and logged 5 verified AI code review fixes in [`AI-USAGE.md`](AI-USAGE.md).
- Tagged Core Java checkpoint as **`v1.0-core-java`**.

#### L. Functional Programming, Streams, Optional/DateTime, Concurrency & Java 21 (Days 13–17)
- **Functional Programming (`FilterEngine.java`)**: `Predicate` composition, `Function` chaining, `Consumer`/`Supplier` hooks, `@FunctionalInterface`, and lambda `SearchStrategy`.
- **Streams & Collectors (`SalesAnalytics.java`)**: Pure functional pipelines using `groupingBy`, `summingDouble`, `summarizingDouble`, `partitioningBy`, `joining`, and `toMap`.
- **Optional & `java.time` (`SubscriptionCalculator.java`)**: Lease expiry countdowns, renewal windows, grace periods, and IST-to-UTC conversions.
- **Concurrency (`PriceAggregator.java`)**: Parallel `CompletableFuture.supplyAsync` + `allOf` aggregation with `exceptionally()` fault tolerance and sequential vs parallel timing comparison.
- **Java 21 Modern APIs (`ModernJavaLab.java`)**: Sealed `ListingLifecycleStatus` hierarchy with exhaustive `switch` expressions, `record`s, text block email templates, and immutable collections (`List.of`, `Set.of`, `Map.of`).

#### M. Relational Database Design, SQL & Transactions (Days 18–23)
- **3NF & ER Diagram**: [`docs/DATABASE-DESIGN.md`](docs/DATABASE-DESIGN.md)
- **Schema, Seed (20+ rows/table) & CRUD**: [`database/schema.sql`](database/schema.sql), [`database/seed.sql`](database/seed.sql), [`database/queries.sql`](database/queries.sql)
- **Joins & 5 FR Business Reports**: [`database/joins.sql`](database/joins.sql), [`database/reports.sql`](database/reports.sql)
- **Constraints, Indexes, EXPLAIN & View**: [`database/constraints.sql`](database/constraints.sql)
- **ACID Transactions & Rollback**: [`database/transactions.sql`](database/transactions.sql)
- **AI Stream & SQL Corrections**: [`AI-USAGE.md`](AI-USAGE.md)

#### N. Spring Core, Spring Boot & RESTful APIs (Days 25–29)
- **Bean & DI Plan**: [`docs/SPRING-BEAN-PLAN.md`](docs/SPRING-BEAN-PLAN.md)
- **Spring Boot 3.3.5 REST API (`backend/`)**: Profile-based YAML (`dev`/`prod`), `@ConfigurationProperties` (`PlatformProperties`), `PropertyApiService`, and `PropertyController` supporting `GET`, `POST` (`201 Created` + `Location`), `PUT`, `PATCH`, `DELETE` (`204 No Content`), nested `/api/v1/properties/{id}/enquiries`, and JSON/XML content negotiation.
- **API Design Table & Postman Collection**: [`docs/API-DESIGN.md`](docs/API-DESIGN.md), [`docs/postman_collection.json`](docs/postman_collection.json)

---

### 5. Maven Build, Test & Run Instructions

```bash
# 1. Core Java Module (75 JUnit 5 Tests)
mvn clean test
mvn exec:java

# 2. Spring Boot REST API Module (MockMvc Tests & Server on :8080)
mvn -f backend/pom.xml clean test
mvn -f backend/pom.xml spring-boot:run
```

---

### 6. Daily Work Log (Tasks 1–10 & Days 11–29)

| Task / Day | Task Description | Files Changed | Validation Performed & Actual Result | Commit Hash | Push Status | Next Task |
| :---: | :--- | :--- | :--- | :--- | :---: | :--- |
| **Task 1** | Convert 8 FRs into user stories, estimate story points, and define Definition of Done (DoD) | `docs/USER-STORIES.md`<br>`README.md` | Verified all 8 FRs mapped to US-01..US-08 with Given-When-Then acceptance criteria, 34 story points estimation, DoR/DoD checklists, and Kanban workflow. | [`c365ff3`](https://github.com/Suganth1795/HCL-project/commit/c365ff3) | **Pushed** | Task 2 |
| **Task 2** | Set up repository docs and `.gitignore`, create Constants class, add 1-week sample data using arrays | `.gitignore`<br>`src/.../Constants.java`<br>`src/.../SampleArrayData.java`<br>`README.md` | Compiled with `javac` (0 errors); executed `SampleArrayData.main()` verifying 7-day tabular report, total collections (INR 276,000), and visit metrics. | [`39b5ccc`](https://github.com/Suganth1795/HCL-project/commit/39b5ccc) | **Pushed** | Task 3 |
| **Task 3** | Prepare Maven parent structure (`pom.xml`) and console menu with one option per functional requirement | `pom.xml`<br>`src/.../ConsoleMenuApp.java`<br>`src/test/.../ConsoleMenuAppTest.java`<br>`README.md` | Executed `mvn clean test` (Java 21): 3/3 tests passed with 0 failures; verified console menu displays FR1-FR8 options, sample report, and exits cleanly. | [`45f12d4`](https://github.com/Suganth1795/HCL-project/commit/45f12d4) | **Pushed** | Task 4 |
| **Task 4** | Create model classes for the three main entities (`Property`, `User`, `Lease`) | `src/.../Property.java`<br>`src/.../User.java`<br>`src/.../Lease.java`<br>`src/test/.../ModelTest.java`<br>`README.md` | Executed `mvn clean test` (Java 21): 8/8 tests passed with 0 failures; validated encapsulation, Comparable sorting by rent, Period duration calculation, and identity contracts. | [`475099a`](https://github.com/Suganth1795/HCL-project/commit/475099a) | **Pushed** | Task 5 |
| **Task 5** | Add BaseEntity, the role hierarchy, and a Strategy interface with two implementations; use feature branch and pull request workflow | `src/.../BaseEntity.java`<br>`src/.../Role.java`<br>`src/.../RoleHierarchy.java`<br>`src/.../SearchCriteria.java`<br>`src/.../SearchStrategy.java`<br>`src/.../CitySearchStrategy.java`<br>`src/.../PriceRangeSearchStrategy.java` | Executed `mvn clean test` (Java 21): 16/16 tests passed with 0 failures; validated BaseEntity audit timestamps, role hierarchy resolution & access rules, and city/price-range search strategies. | [`fe360ff`](https://github.com/Suganth1795/HCL-project/commit/fe360ff) | **Pushed** | Task 6 |
| **Task 6** | Add custom exception package, enforce two business rules, and recover from errors in the menu | `src/.../ListingValidationException.java`<br>`src/.../PropertyNotFoundException.java`<br>`src/.../UnauthorizedAccessException.java`<br>`src/.../InvalidStateTransitionException.java`<br>`src/.../BusinessRuleEnforcer.java` | Executed `mvn clean test` (Java 21): 26/26 tests passed with 0 failures; validated custom checked/unchecked exceptions, financial/ownership business rules, multi-catch, and in-menu error recovery. | [`4f7ff51`](https://github.com/Suganth1795/HCL-project/commit/4f7ff51) | **Pushed** | Task 7 |
| **Task 7** | Use List, Set, and Queue and implement FR1–FR3 in the console application | `src/.../ApprovalQueueService.java`<br>`src/.../ListingService.java`<br>`src/.../ListingServiceImpl.java`<br>`src/.../ConsoleMenuApp.java` | Executed `mvn clean test` (Java 21): 34/34 tests passed with 0 failures; validated List catalog & search results, Set deduplicated favourites & cities, Queue FIFO admin moderation, and interactive FR1-FR3 workflows. | [`72ad858`](https://github.com/Suganth1795/HCL-project/commit/72ad858) | **Pushed** | Task 8 |
| **Task 8** | Use Maps, a sorted report, and two Comparators; implement FR4–FR6 | `src/.../PropertyComparators.java`<br>`src/.../Enquiry.java`<br>`src/.../VisitRequest.java`<br>`src/.../ListingServiceImpl.java`<br>`src/.../ConsoleMenuApp.java` | Executed `mvn clean test` (Java 21): 46/46 tests passed with 0 failures; validated single and multi-field Comparators, city-grouped Map reports, FR4 user favourites Map, FR5 inquiries/visits Maps, and FR6 digital lease Map contract. | [`0c00a3d`](https://github.com/Suganth1795/HCL-project/commit/0c00a3d) | **Pushed** | Task 9 |
| **Task 9** | Create CrudRepository<T, ID> and reusable InMemoryRepository implementations, and load seed data from CSV | `src/.../CrudRepository.java`<br>`src/.../InMemoryGenericRepository.java`<br>`src/.../InMemoryPropertyRepository.java`<br>`src/.../CsvSeedLoader.java`<br>`src/main/resources/data/properties.csv` | Executed `mvn clean test` (Java 21): 63/63 tests passed with 0 failures; validated generic type parameters & lambda functional hooks, thread-safe ConcurrentHashMap storage, domain repository queries, and CSV seed loading. | [`b33246f`](https://github.com/Suganth1795/HCL-project/commit/b33246f) | **Pushed** | Task 10 |
| **Task 10** | Review memory pitfalls and document stack/heap diagram for one business method | `docs/MEMORY-ANALYSIS.md`<br>`README.md` | Documented JVM runtime memory regions, reviewed 5 critical enterprise memory pitfalls with platform mitigations, produced comprehensive visual Stack & Heap execution trace for `ListingServiceImpl.createLease()`. | [`158e12f`](https://github.com/Suganth1795/HCL-project/commit/158e12f) | **Pushed** | Day 11 |
| **Day 11** | AI Integration (Core Java): RentDue entity + repo + FR7–FR8 + `AI-USAGE.md` | `src/.../RentDue.java`<br>`src/.../InMemoryRentDueRepository.java`<br>`src/.../RentServiceImpl.java`<br>`AI-USAGE.md` | Executed `mvn clean test`: 67/67 passed; logged 5 genuine AI review fixes. | [`2e8077e`](https://github.com/Suganth1795/HCL-project/commit/2e8077e) | **Pushed** | Day 12 |
| **Day 12** | Assessment 1 — Core Java Checkpoint & tag `v1.0-core-java` | Repository tag `v1.0-core-java` | Integrated Days 1–11; 67/67 tests passing; tagged & pushed `v1.0-core-java`. | [`39f83a6`](https://github.com/Suganth1795/HCL-project/commit/39f83a6) | **Pushed** | Day 13 |
| **Day 13** | Functional Programming: `FilterEngine` & lambda strategies | `src/.../FilterEngine.java`<br>`src/test/.../FilterEngineTest.java` | Validated `Predicate` composition, `Function` chains, `Consumer`/`Supplier`, and lambda `SearchStrategy`. | [`ba7a3a0`](https://github.com/Suganth1795/HCL-project/commit/ba7a3a0) | **Pushed** | Day 14 |
| **Day 14** | Streams API: `SalesAnalytics` & refactored Stream reports | `src/.../SalesAnalytics.java`<br>`src/.../ListingServiceImpl.java`<br>`src/test/.../SalesAnalyticsTest.java` | Validated `Collectors.groupingBy`, `summarizingDouble`, `partitioningBy`, `joining`, `toMap`. | [`fa56f6a`](https://github.com/Suganth1795/HCL-project/commit/fa56f6a) | **Pushed** | Day 15 |
| **Day 15** | Optional & `java.time`: `SubscriptionCalculator` | `src/.../SubscriptionCalculator.java`<br>`src/test/.../SubscriptionCalculatorTest.java` | Validated `Optional` lookups, `LocalDate` grace periods, and IST-to-UTC conversion (72/72 tests). | [`d5db018`](https://github.com/Suganth1795/HCL-project/commit/d5db018) | **Pushed** | Day 16 |
| **Day 16** | Concurrency Essentials: `PriceAggregator` (`CompletableFuture`) | `src/.../PriceAggregator.java`<br>`src/test/.../PriceAggregatorTest.java` | Verified parallel `CompletableFuture.allOf` faster than sequential + `exceptionally()` recovery. | [`97ef399`](https://github.com/Suganth1795/HCL-project/commit/97ef399) | **Pushed** | Day 17 |
| **Day 17** | Java 9–21 Features: `ModernJavaLab` | `src/.../ModernJavaLab.java`<br>`src/test/.../ModernJavaLabTest.java` | Verified sealed types, switch expressions, records, text blocks, immutable collections (75/75 tests). | [`e3188f5`](https://github.com/Suganth1795/HCL-project/commit/e3188f5) | **Pushed** | Day 18 |
| **Day 18** | Relational Database Concepts: 3NF & ER Diagram | `docs/DATABASE-DESIGN.md` | Documented 1NF → 2NF → 3NF normalisation and Mermaid ER diagram for all 8 tables. | [`9a419ba`](https://github.com/Suganth1795/HCL-project/commit/9a419ba) | **Pushed** | Day 19 |
| **Day 19** | CRUD Operations: `schema.sql`, `seed.sql`, `queries.sql` | `database/schema.sql`<br>`database/seed.sql`<br>`database/queries.sql` | Created clean MySQL 8 DDL, 20+ rows per main table, and transactional CRUD queries. | [`4b4ce92`](https://github.com/Suganth1795/HCL-project/commit/4b4ce92) | **Pushed** | Day 20 |
| **Day 20** | Joins & Aggregations: `joins.sql` & 5 FR reports | `database/joins.sql`<br>`database/reports.sql` | Authored `INNER`/`LEFT`/`SELF` joins and 5 `GROUP BY`/`HAVING` FR business reports. | [`032ef78`](https://github.com/Suganth1795/HCL-project/commit/032ef78) | **Pushed** | Day 21 |
| **Day 21** | Views, Indexing & Constraints | `database/constraints.sql` | Added `CHECK` constraints, 2 composite indexes + `EXPLAIN`, and `v_active_lease_rent_summary` view. | [`2a6328b`](https://github.com/Suganth1795/HCL-project/commit/2a6328b) | **Pushed** | Day 22 |
| **Day 22** | Transactions: ACID locking & rollback | `database/transactions.sql` | Documented `SELECT ... FOR UPDATE` lease locking and `SAVEPOINT`/`ROLLBACK` consistency demo. | [`9798392`](https://github.com/Suganth1795/HCL-project/commit/9798392) | **Pushed** | Day 23 |
| **Day 23** | AI Integration (Modern Java + SQL) | `AI-USAGE.md` | Logged 2 verified AI stream corrections and 2 verified AI SQL corrections. | [`56aae64`](https://github.com/Suganth1795/HCL-project/commit/56aae64) | **Pushed** | Day 25 |
| **Day 25** | Spring Core Concepts: Bean & DI plan | `docs/SPRING-BEAN-PLAN.md` | Documented all beans, scopes, and constructor injection wiring. | [`7d9f88a`](https://github.com/Suganth1795/HCL-project/commit/7d9f88a) | **Pushed** | Day 26 |
| **Day 26** | Spring Boot Fundamentals | `backend/pom.xml`<br>`backend/src/main/.../PropertyApiService.java`<br>`application*.yml` | Created Spring Boot 3.3.5 skeleton with `dev`/`prod` profiles and `@ConfigurationProperties`. | [`2f9fc39`](https://github.com/Suganth1795/HCL-project/commit/2f9fc39) | **Pushed** | Day 27 |
| **Day 27** | REST Design Principles | `docs/API-DESIGN.md` | Authored complete `/api/v1` REST design table (methods, DTOs, status codes). | [`3e320be`](https://github.com/Suganth1795/HCL-project/commit/3e320be) | **Pushed** | Day 28 |
| **Day 28** | RESTful API Development — Part 1 | `backend/.../PropertyRequest.java`<br>`backend/.../PropertyResponse.java` | Created Java record DTOs and core CRUD endpoints. | [`fe14d0e`](https://github.com/Suganth1795/HCL-project/commit/fe14d0e) | **Pushed** | Day 29 |
| **Day 29** | RESTful API Development — Part 2 | `backend/.../PropertyController.java`<br>`backend/.../PropertyControllerTest.java`<br>`docs/postman_collection.json` | Executed `mvn -f backend/pom.xml clean test`: 2/2 MockMvc tests passed (JSON/XML, `POST` 201 + `Location`, `PATCH`, nested `/enquiries`, `DELETE` 204). | [`512e969`](https://github.com/Suganth1795/HCL-project/commit/512e969) | **Pushed** | Complete |

---

### 7. Repository & Backlog Links
- **GitHub Repository**: [https://github.com/Suganth1795/HCL-project.git](https://github.com/Suganth1795/HCL-project.git)
- **Target Branch**: `main`