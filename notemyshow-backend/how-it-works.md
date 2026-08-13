# NoteMyShow Backend - Architectural Design & Data Flow Guide ("How It Works")

Welcome to the **NoteMyShow** (BookMyShow Clone) backend architecture guide. This document details how the microservices communicate, store data across polyglot persistence engines (RDBMS + MongoDB + Redis), orchestrate distributed transactions via SAGA, handle concurrency with Redis locks, process Stripe payments, and dispatch notifications.

---

## 1. System Architecture Diagram

```mermaid
graph TD
    Client([Client Apps / Web / Mobile]) -->|REST Calls| Gateway[gateway-service :8080]
    
    subgraph Edge & Routing
        Gateway --> Auth[auth-service :8081]
        Gateway --> User[user-service :8082]
        Gateway --> Movie[movie-service :8083]
        Gateway --> Theatre[theatre-service :8084]
        Gateway --> Show[show-service :8085]
        Gateway --> Booking[booking-service :8086]
        Gateway --> Payment[payment-service :8087]
        Gateway --> Notif[notification-service :8088]
    end

    subgraph Data & Concurrency Tier
        User --> Postgres[(PostgreSQL - RDBMS)]
        Movie --> Postgres
        Movie --> Caffeine[Caffeine / Spring Cache]
        Theatre --> Postgres
        Theatre --> Mongo[(Spring Data MongoDB)]
        Show --> Postgres
        Show --> Mongo
        Show --> Redis[(Redis Distributed Seat Locks)]
        Booking --> Postgres
        Payment --> Postgres
        Payment --> Stripe[Stripe API / Webhooks]
        Notif --> Postgres
    end

    subgraph Central Shared Module
        Common[:common Module - Shared DTOs & Events]
    end
```

---

## 2. Microservices Overview & Roles

| Service | Primary Responsibility | Storage Technology | Central DTOs Used |
| :--- | :--- | :--- | :--- |
| **`gateway-service`** | Unified API routing (`/api/v1/*`), SSL termination, rate limiting. | In-Memory Routing Table | None |
| **`auth-service`** | User login, password hash verification, JWT token issuance. | PostgreSQL (`users`) | `LoginRequest`, `LoginResponse` |
| **`user-service`** | User registration, profile lookups. | PostgreSQL (`users`) | `CreateUserRequest`, `UserDto` |
| **`movie-service`** | Movie catalog, genres, ratings with L1/L2 caching. | PostgreSQL (`movies`) + Caffeine | `CreateMovieRequest`, `MovieDto` |
| **`theatre-service`** | Theatre complexes & physical Screen Layout templates. | PostgreSQL (`theatres`) + MongoDB (`screens`) | `CreateTheatreRequest`, `TheatreDto`, `ScreenDto`, `ScreenSeatGrid` |
| **`show-service`** | Screening timetable & Per-Show real-time seat layouts & Redis locks. | PostgreSQL (`shows`) + MongoDB (`show_seat_layouts`) + Redis | `CreateShowRequest`, `ShowDto`, `ShowSeatLayoutDto` |
| **`booking-service`** | SAGA Orchestrator for distributed booking transactions. | PostgreSQL (`bookings`) | `CreateBookingRequest`, `BookingDto` |
| **`payment-service`** | Stripe PaymentIntent creation & Stripe Webhook verifier. | PostgreSQL (`payments`) + Stripe SDK | `StripeWebhookPayload` |
| **`notification-service`** | Email & SMS ticket dispatch. | PostgreSQL (`notifications`) | `TicketNotificationEvent` |

---

## 3. Core Data Flows & Execution Scenarios

### Scenario A: Screen Seat Layout Template Creation (`theatre-service`)

1. Cinema Admin submits `POST /api/v1/theatres/screens` with grid dimensions and seating categories (`VIP`, `PREMIUM`, `REGULAR`, `AISLE`).
2. `TheatreService` calls `SeatLayoutValidator.validateAndBuildGrid` to validate non-empty bookable seats and column bounds.
3. The seat grid is stored as a native BSON document array in Spring Data MongoDB (`screens` collection).

```mermaid
sequenceDiagram
    autonumber
    Admin ->> TheatreService: POST /api/v1/theatres/screens
    TheatreService ->> SeatLayoutValidator: validateAndBuildGrid()
    SeatLayoutValidator -->> TheatreService: Validated ScreenSeatGrid
    TheatreService ->> Mongo (screens): save(ScreenDocument)
    Mongo (screens) -->> TheatreService: Saved ScreenDocument
    TheatreService -->> Admin: 200 OK (ScreenDto with BSON Seats)
```

---

### Scenario B: Show Scheduling & Per-Show Seat Initialization (`show-service`)

1. Admin schedules a movie screening via `POST /api/v1/shows`.
2. `ShowService` creates a `ShowEntity` in PostgreSQL for relational schedule queries (`findByMovieId`).
3. `ShowService` automatically initializes a per-show seat layout document (`ShowSeatLayoutDocument`) in MongoDB (`show_seat_layouts` collection) with individual seat statuses (`AVAILABLE`) and per-show seat pricing (`ticketPrice * priceMultiplier`).

```mermaid
sequenceDiagram
    autonumber
    Admin ->> ShowService: POST /api/v1/shows
    ShowService ->> PostgreSQL (shows): save(ShowEntity)
    ShowService ->> MongoDB (show_seat_layouts): save(ShowSeatLayoutDocument)
    ShowService -->> Admin: 200 OK (ShowDto)
```

---

### Scenario C: Real-Time Seat Availability Query (`show-service`)

1. User opens the seat selection screen for a show: `GET /api/v1/shows/{showId}/seat-layout`.
2. `ShowService` queries `ShowSeatLayoutMongoRepository` to fetch the per-show seat document from MongoDB.
3. `ShowService` scans active Redis keys matching `show:{showId}:seat:*`.
4. If a seat has an active Redis key, its status is dynamically updated to `LOCKED` in the API response.

---

### Scenario D: SAGA Booking Orchestration & Concurrency Locking (`booking-service`)

When a user initiates a booking via `POST /api/v1/bookings`, `BookingService` executes a **SAGA Orchestration Pattern**:

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Booking as booking-service
    participant Show as show-service
    participant Redis as Redis Cache
    participant Mongo as MongoDB
    participant Payment as payment-service
    participant Stripe as Stripe API

    User ->> Booking: POST /api/v1/bookings
    Booking ->> Booking: Create Booking Entity (PENDING)
    
    rect rgb(240, 248, 255)
        Note over Booking, Redis: Phase 1: Lock Seats (SAGA Step 1)
        Booking ->> Show: POST /api/v1/shows/lock-seats (LockSeatsCommand)
        Show ->> Redis: SETNX show:{id}:seat:{num} {bookingId} (TTL 10m)
        alt Lock Acquired
            Redis -->> Show: OK
            Show -->> Booking: SeatLockedEvent (SUCCESS)
        else Lock Failed (Seat Already Locked)
            Redis -->> Show: Key Exists
            Show -->> Booking: SeatLockException
            Booking ->> Booking: Update Status (FAILED)
            Booking -->> User: 400 Bad Request (Seat Already Locked)
        end
    end

    rect rgb(255, 240, 245)
        Note over Booking, Stripe: Phase 2: Payment Authorization (SAGA Step 2)
        Booking ->> Payment: POST /api/v1/payments/initiate (InitiatePaymentCommand)
        Payment ->> Stripe: Stripe PaymentIntent.create()
        Stripe -->> Payment: PaymentIntent (pi_...)
        Payment -->> Booking: PaymentCompletedEvent
    end

    rect rgb(240, 255, 240)
        Note over Booking, User: Phase 3: Booking Confirmation
        Booking ->> Booking: Update Status (CONFIRMED)
        Booking -->> User: 200 OK (BookingDto CONFIRMED)
    end

    rect rgb(255, 255, 240)
        Note over Payment, Booking: Webhook Asynchronous Verification
        Stripe ->> Payment: POST /api/v1/payments/stripe/webhook (payment_intent.succeeded)
        Payment ->> Payment: Update Payment Status (SUCCESS)
    end
```

#### SAGA Compensating Actions (Failure Handling):
- If payment fails or times out, `BookingService` issues an `UnlockSeatsCommand` to `show-service`.
- `ShowService` releases the Redis keys for `show:{showId}:seat:{seatNumber}`, making the seats instantly available to other users.

---

## 4. Polyglot Persistence Matrix

```text
               +----------------------------------------+
               |             Client Request             |
               +----------------------------------------+
                                   |
                                   v
                      +--------------------------+
                      |     gateway-service      |
                      +--------------------------+
                                   |
           +-----------------------+-----------------------+
           |                       |                       |
           v                       v                       v
+--------------------+   +--------------------+   +--------------------+
|  Relational RDBMS  |   |  NoSQL MongoDB     |   |   Redis Cache      |
|  (PostgreSQL/H2)   |   |  (Document Store)  |   | (In-Memory Key/Val)|
+--------------------+   +--------------------+   +--------------------+
| • Users            |   | • Screen Layouts   |   | • Seat Locks (10m) |
| • Movies           |   | • Per-Show Layouts |   | • Catalog Cache    |
| • Theatres         |   | • Dynamic Grid BSON|   | • Session Tokens   |
| • Shows (Schedule) |   +--------------------+   +--------------------+
| • Bookings (SAGA)  |
| • Payments         |
+--------------------+
```

---

## 5. Security & Multi-Module Best Practices

1. **Centralized DTO Library (`:common` module)**:
   - Eliminates duplicate data representations across services.
   - Enforces uniform contract schemas for REST communication and Spring `@HttpExchange` RestClient proxies.

2. **Strict Null Safety in Unit Testing**:
   - Tests use typed matchers (`any(CreateUserRequest::class.java) ?: dummyReq`) to comply with Kotlin non-null type assertions and prevent Mockito null check failures.

3. **Production Readiness**:
   - Distributed Docker builds via GitHub Actions workflows.
   - ArgoCD GitOps synchronizations from `notemyshow-deployments/kubernetes/helm`.
   - Terraform infrastructure provisioning for AWS EKS and GCP GKE clusters.
