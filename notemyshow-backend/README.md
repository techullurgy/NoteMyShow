# NoteMyShow backend

Spring Boot 4 microservices written in Kotlin on WebFlux with coroutines. Every service shares one
contract with the Compose Multiplatform clients: the `notemyshow-common` composite build (DTOs,
`ApiRoutes`, `SeatLayoutRules`, `BookingPricing` and the sample catalogue).

## Services

| Service | Port | Owns | Stores |
|---|---|---|---|
| gateway-service | 8080 | Single public entry point; strips `X-Internal-Token` and never forwards `/internal/**` | – |
| auth-service | 8081 | Register, login, phone/email OTP, JWT access and refresh tokens | Postgres, Redis |
| user-service | 8082 | Profiles, verification flags, cities | Postgres |
| movie-service | 8083 | Movie catalogue | MongoDB |
| theatre-service | 8084 | Theatres (Postgres) and screen seat layouts (MongoDB) | Postgres, MongoDB |
| show-service | 8085 | Schedule, per-show seat maps, seat holds | Postgres, MongoDB, Redis |
| booking-service | 8086 | Booking SAGA orchestrator | Cassandra |
| payment-service | 8087 | Stripe PaymentIntents, webhooks, refunds | Postgres, Stripe |
| notification-service | 8088 | Booking and OTP messages, delivery log | Cassandra |

`platform/` is a shared library that every service except the gateway depends on. It provides:
- JWT resource-server security and the internal-token filter;
- the `DomainException` → `ApiError` mapping;
- the kotlinx-serialization codecs (Jackson is excluded);
- AOP auditing (`@Audited`) and endpoint timing;
- the `InternalClient` used for service-to-service calls.

## Clean Architecture, per service

```
api/      controllers + DTO mappers     ──▶ domain
data/     adapters for Postgres/Mongo/   ──▶ domain (implements its ports)
          Cassandra/Redis/Stripe/HTTP
domain/   models, ports (interfaces), use cases; no Spring, no drivers
config/   *Wiring: the composition root that binds ports to adapters
```

Every external dependency sits behind a port, for example `SeatLockStore`, `PaymentProvider`,
`BookingRepository` or `OtpSender`. That keeps the domain testable with fakes: see `*/test/**/domain`.

## Seat inventory and the booking SAGA

1. **Lock.** The booking service asks show-service to lock the seats. A Lua script sets every
   `show:{showId}:seat:{seat}` key with a TTL, or none of them. Released or expired holds free the
   seats automatically. Only the booking that holds a seat can release it, through a compare-and-delete script.
2. **Price.** `BookingPricing` from common is used, so the clients show the same breakdown.
3. **Pay.** payment-service creates one Stripe PaymentIntent per booking, keyed for idempotency. The
   booking becomes `PENDING_PAYMENT` with an 8-minute hold.
4. **Settle.** The Stripe webhook, or `…/simulate` in test mode, reports the outcome to the booking:
   - success → the seats are confirmed into the Mongo seat map (`$addToSet`) and the booking is `CONFIRMED`;
   - seats lost in the meantime → the payment is refunded and the booking is `FAILED`;
   - failure or cancellation → the seats are released and the booking is `FAILED`.
5. Any step that fails releases the seats (compensation). If a pending booking is read after its hold,
   it expires lazily.

Held seats are reported as **Booked** in the seat layout, the same as in the clients' demo mode.

## Running locally

All images are built from the **repository root**, because the build includes `../notemyshow-common`
and `../gradle/app.versions.toml`.

```bash
cd notemyshow-backend
docker compose up -d --build
```

The API is then served at `http://localhost:8080/api/v1`. Sample movies, theatres and seven days of
shows are seeded on start-up (`nms.seed.enabled`), using the same ids as the clients' demo data.

To run services from the IDE, start only the data stores:

```bash
docker compose -f docker-composes/datastores-docker-compose.yaml up -d
```

Tests (domain tests plus the platform integration test):

```bash
gradle test
```

Use the checked-in wrapper (`./gradlew`, Gradle 9.9.3). The services build and run on JDK 25; `notemyshow-common` is compiled to Java 21 bytecode so the Android app can consume it.

## Configuration

| Variable | Used by | Default |
|---|---|---|
| `SERVER_PORT` | all | see table above |
| `JWT_SECRET` | all but gateway | dev secret; **must** be ≥ 32 bytes and identical everywhere |
| `INTERNAL_TOKEN` | all but gateway | `local-internal-token` |
| `R2DBC_URL`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | auth, user, theatre, show, payment | `r2dbc:postgresql://localhost:5432/notemyshow_<svc>` |
| `MONGODB_URI` | movie, theatre, show | `mongodb://localhost:27017/notemyshow_<svc>` |
| `REDIS_HOST`, `REDIS_PORT` | auth, show | `localhost:6379` |
| `CASSANDRA_CONTACT_POINTS`, `CASSANDRA_DC`, `CASSANDRA_KEYSPACE` | booking, notification | `localhost:9042`, `datacenter1` |
| `SERVICES_<NAME>` | callers, e.g. `SERVICES_SHOW` | `http://localhost:<port>` |
| `PAYMENTS_PROVIDER` | payment | `simulated` (`stripe` for real Stripe test mode) |
| `PAYMENTS_TEST_MODE` | payment | `true`; refuses `sk_live_` keys |
| `STRIPE_API_KEY`, `STRIPE_PUBLISHABLE_KEY`, `STRIPE_WEBHOOK_SECRET` | payment | empty |
| `ADMIN_EMAILS` | auth | comma-separated emails that get the `ADMIN` role |
| `SHOWS_ZONE` | show | `Asia/Kolkata` |
| `CORS_ORIGINS` | gateway | `*` |

The databases are created by `infra-helpers/postgres/init-databases.sql`, and the Cassandra keyspaces
by `infra-helpers/cassandra/init-keyspaces.cql`. Tables come from each service's `schema.sql`, or
from Cassandra's `create_if_not_exists`.

To use real Stripe in test mode, set `PAYMENTS_PROVIDER=stripe` and the keys. Then forward webhooks:

```bash
stripe listen --forward-to localhost:8080/api/v1/payments/webhooks/stripe
```

Set the printed `whsec_…` as `STRIPE_WEBHOOK_SECRET`.

> The Helm chart in `notemyshow-deployments` still passes the previous `SPRING_DATASOURCE_*`
> variables. Map it to the variables above, and add Cassandra, before deploying this version.

See `api_docs.md` for the endpoints and `db_docs.md` for the data model.

## Building part of the backend

All ten Gradle modules load by default. To load only some, copy `settings.local.properties.example` to
`settings.local.properties` (git-ignored) in this folder, e.g. `modules=booking-service, payment-service`.
Only those modules plus what they depend on (every service except the gateway pulls in `platform`) are
included. Delete the file to load everything again. The logic lives in `../gradle/local-modules.settings.gradle.kts`.
