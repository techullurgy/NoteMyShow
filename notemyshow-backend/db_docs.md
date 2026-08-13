# NoteMyShow Backend - Database & Persistence Documentation

This document describes the database design, entity schemas, data models, table relationships, repository query interfaces, NoSQL MongoDB document stores, and caching strategies used across all microservices in the NoteMyShow backend platform.

---

## 1. Architecture & Persistence Strategy

NoteMyShow follows the **Database per Service** and **Polyglot Persistence** architectural pattern:

* **Relational Persistence (RDBMS - PostgreSQL / H2):** JPA Entities mapped via Hibernate for core entity metadata (`users`, `movies`, `theatres`, `shows`, `bookings`, `payments`).
* **Document Persistence (NoSQL - Spring Data MongoDB):** Native BSON document storage for screen seat layout templates (`screens`) and per-show seat layouts (`show_seat_layouts`).
* **Distributed Caching & Concurrency Control:** Redis key-value store for transient seat locks (`show:{id}:seat:{num}`) and query caching.
* **Primary Key Strategy:** Application-generated UUIDs (`UUID.randomUUID().toString()`) stored as `VARCHAR(255)` / `String` primary keys across all tables and collections.

---

## 2. Service Schemas & Data Models

### 2.1 User Service (`users` table - RDBMS)
Stores user account profiles.

#### Entity Definition: `UserEntity`
* **Table Name:** `users`

| Column | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `VARCHAR(255)` | `PRIMARY KEY` | Unique User UUID |
| `name` | `VARCHAR(255)` | `NOT NULL` | Full Name of the user |
| `email` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | User email address |
| `phone_number` | `VARCHAR(255)` | `NOT NULL` | Contact phone number |

#### Repository Queries: `UserJpaRepository`
- `findByEmail(email: String): Optional<UserEntity>` (Used for authentication lookup)

---

### 2.2 Movie Service (`movies` table - RDBMS)
Catalog of movies available for screening.

#### Entity Definition: `MovieEntity`
* **Table Name:** `movies`

| Column | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `VARCHAR(255)` | `PRIMARY KEY` | Unique Movie UUID |
| `title` | `VARCHAR(255)` | `NOT NULL` | Movie title |
| `genre` | `VARCHAR(255)` | `NOT NULL` | Genre (e.g. Sci-Fi, Action) |
| `language` | `VARCHAR(255)` | `NOT NULL` | Primary language |
| `duration_minutes` | `INT` | `NOT NULL` | Duration in minutes |
| `rating` | `DOUBLE PRECISION` | `NOT NULL` | Rating score (e.g. 8.8) |

#### Cache Annotations:
- `@Cacheable("movies")` for full list queries
- `@Cacheable(value = ["movie"], key = "#id")` for single movie lookup

---

### 2.3 Theatre Service (`theatres` RDBMS & `screens` MongoDB Collection)

#### Table 1: `theatres` (RDBMS)
Stores cinema complexes and theatre properties.

##### Entity Definition: `TheatreEntity`

| Column | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `VARCHAR(255)` | `PRIMARY KEY` | Unique Theatre UUID |
| `name` | `VARCHAR(255)` | `NOT NULL` | Theatre name (e.g., PVR Cinemas) |
| `city` | `VARCHAR(255)` | `NOT NULL` | City location |
| `address` | `VARCHAR(255)` | `NOT NULL` | Street address |
| `total_screens` | `INT` | `NOT NULL` | Total screen count |

---

#### Document Collection 2: `screens` (Spring Data MongoDB)
Stores physical screen grid templates natively as BSON document arrays.

##### Document Definition: `ScreenDocument`
* **Collection Name:** `screens`

| BSON Field | Data Type | Description |
| :--- | :--- | :--- |
| `_id` | `String` | Screen UUID |
| `theatreId` | `String` | Foreign reference to `theatres.id` |
| `name` | `String` | Screen name (e.g., IMAX 1) |
| `totalRows` | `Integer` | Grid row count |
| `totalColumns` | `Integer` | Grid column count |
| `totalSeats` | `Integer` | Total bookable seat count |
| `seats` | `Array<SeatLayoutItem>` | Native BSON array of seat layout items |

##### BSON Document Example:
```json
{
  "_id": "scr_101",
  "theatreId": "th_2001",
  "name": "IMAX Screen 1",
  "totalRows": 10,
  "totalColumns": 12,
  "totalSeats": 120,
  "seats": [
    {
      "seatNumber": "A1",
      "rowName": "A",
      "columnNumber": 1,
      "gridRow": 0,
      "gridColumn": 0,
      "isAisleSpace": false,
      "category": "VIP",
      "priceMultiplier": 1.5
    }
  ]
}
```

#### Repository Queries: `ScreenMongoRepository`
- `findByTheatreId(theatreId: String): List<ScreenDocument>`

---

### 2.4 Show Service (`shows` RDBMS, `show_seat_layouts` MongoDB Collection & Redis Cache)

#### Table: `shows` (RDBMS)
Schedules movie screenings for a specific theatre screen and time.

##### Entity Definition: `ShowEntity`

| Column | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `VARCHAR(255)` | `PRIMARY KEY` | Unique Show UUID |
| `movie_id` | `VARCHAR(255)` | `NOT NULL, INDEX` | Foreign reference to `movies.id` |
| `theatre_id` | `VARCHAR(255)` | `NOT NULL, INDEX` | Foreign reference to `theatres.id` |
| `screen_id` | `VARCHAR(255)` | `NOT NULL` | Foreign reference to `screens.id` |
| `start_time` | `VARCHAR(255)` | `NOT NULL` | ISO 8601 UTC timestamp string |
| `ticket_price` | `DOUBLE PRECISION` | `NOT NULL` | Base ticket price |

---

#### Document Collection: `show_seat_layouts` (Spring Data MongoDB)
Stores real-time per-show seat layouts, seat pricing, and individual seat reservation statuses (`AVAILABLE`, `LOCKED`, `BOOKED`).

##### Document Definition: `ShowSeatLayoutDocument`
* **Collection Name:** `show_seat_layouts`

| BSON Field | Data Type | Description |
| :--- | :--- | :--- |
| `_id` | `String` | Show UUID (`showId`) |
| `movieId` | `String` | Foreign reference to `movies.id` |
| `theatreId` | `String` | Foreign reference to `theatres.id` |
| `screenId` | `String` | Foreign reference to `screens.id` |
| `seats` | `Array<ShowSeatItem>` | Real-time seat state items |

##### Nested BSON Item: `ShowSeatItem`
- `seatNumber`: String (e.g., `"A1"`)
- `rowName`: String
- `columnNumber`: Int
- `gridRow`: Int
- `gridColumn`: Int
- `isAisleSpace`: Boolean
- `category`: String (`"VIP"`, `"PREMIUM"`, `"REGULAR"`)
- `price`: Double (Calculated per-show seat price)
- `status`: String (`"AVAILABLE"`, `"LOCKED"`, `"BOOKED"`)
- `lockedByBookingId`: String? (Booking UUID holding the lock)

---

#### Distributed Seat Locks in Redis (`RedisSeatLockAdapter`)
Temporary, sub-millisecond TTL-backed distributed seat locking.

* **Key Pattern:** `show:{showId}:seat:{seatNumber}`
* **Value:** `{bookingId}`
* **Default TTL:** 10 minutes (`Duration.ofMinutes(10)`)
* **Operations:**
  - `lockSeat`: Atomic `SETNX` (`setIfAbsent`) with 10-minute expiration.
  - `unlockSeat`: Releases lock if current value matches `{bookingId}`.
  - `getLockedSeatsForShow`: Scans keys matching `show:{showId}:seat:*`.

---

### 2.5 Booking Service (`bookings` table - RDBMS)
Tracks user reservations and SAGA checkout orchestration states.

#### Entity Definition: `BookingEntity`
* **Table Name:** `bookings`

| Column | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `VARCHAR(255)` | `PRIMARY KEY` | Unique Booking UUID |
| `user_id` | `VARCHAR(255)` | `NOT NULL, INDEX` | Foreign reference to `users.id` |
| `show_id` | `VARCHAR(255)` | `NOT NULL` | Foreign reference to `shows.id` |
| `seat_numbers` | `VARCHAR(255)` | `NOT NULL` | Comma-separated seat list (e.g. `"A1,A2"`) |
| `total_amount` | `DOUBLE PRECISION` | `NOT NULL` | Calculated booking total |
| `status` | `VARCHAR(255)` | `NOT NULL` | Enum string (`BookingStatus`) |

---

### 2.6 Payment Service (`payments` table - RDBMS)
Records payment transactions and Stripe SDK payment intent IDs.

#### Entity Definition: `PaymentEntity`
* **Table Name:** `payments`

| Column | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `VARCHAR(255)` | `PRIMARY KEY` | Unique Payment UUID |
| `booking_id` | `VARCHAR(255)` | `NOT NULL, INDEX` | Foreign reference to `bookings.id` |
| `user_id` | `VARCHAR(255)` | `NOT NULL` | Foreign reference to `users.id` |
| `amount` | `DOUBLE PRECISION` | `NOT NULL` | Payment transaction amount |
| `stripe_payment_intent_id` | `VARCHAR(255)` | `NOT NULL` | Stripe PaymentIntent ID (`pi_...`) |
| `status` | `VARCHAR(255)` | `NOT NULL` | Enum string (`PaymentStatus`) |

---

## 3. Entity Relationship & Cross-Service References

```
[ users (user-service RDBMS) ] 
       │ (Logical ref: userId)
       ▼
[ bookings (booking-service RDBMS) ] ◄── (Logical ref: bookingId) ── [ payments (payment-service RDBMS) ]
       │ (Logical ref: showId)
       ▼
[ shows (show-service RDBMS & MongoDB) ] ──► [ show_seat_layouts (MongoDB) ]
   │                 │                          ▲
   │                 │                          │ (Redis Lock: show:{id}:seat:{num})
   │ (movieId)       │ (theatreId / screenId)   │
   ▼                 ▼                          │
[ movies ]     [ theatres ] ── (1:N) ──► [ screens (MongoDB Collection) ]
```
