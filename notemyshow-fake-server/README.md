# NoteMyShow fake server

One Ktor process that stands in for the whole backend: the gateway and all eight services
(auth, user, movie, theatre, show, booking, payment, notification). No Postgres, MongoDB,
Cassandra, Redis, Kafka, Eureka or Config Server is needed. Everything lives in memory and
starts seeded.

Use it to run the apps against a real HTTP API on a laptop, in CI or in UI tests.

## How it stays the same as the backend

- **The rules are the backend's own code.** At build time the `backendDomain` task copies every
  `*-service/**/domain/**/*.kt` file, plus the platform `DomainException`, from
  `../notemyshow-backend` and compiles them as they are. Use cases, policies, pricing, the OTP
  rules and the booking SAGA cannot drift: a change in the backend is a change here on the next build.
- **Only the edges are new.** The ports the domain declares are filled with in-memory adapters
  that copy what the real databases do:
  - column length and unique checks fail with a 500, as a database constraint would;
  - Postgres keeps timestamps to microseconds and Cassandra to milliseconds;
  - Redis keys expire;
  - Mongo saves are upserts.
  Calls between services run in-process, but they still go through JSON and the same error
  translation as `InternalClient`.
- **The HTTP layer copies Spring.** It has the same routes, status codes, `ApiError` bodies,
  security rules (HS256 JWT, public paths, admin-only endpoints) and CORS. Spring's own input
  errors are copied too: a missing query parameter, an empty body, an unsupported content type
  (415), an unsupported method (405), an unknown path (404) and the gateway's default 404 page.
  Internal routes (`/internal/**`) are not exposed, as at the gateway.
- **Payments use the backend's simulated provider** (test mode). Settle an intent with
  `POST /api/v1/payments/intents/{id}/simulate`, as the apps do.

`test/` holds the parity tests, which drive the server over HTTP:
- register, verify, login and refresh;
- phone OTP login;
- the public catalogue;
- the booking SAGA: confirm, fail, cancel and seat conflicts;
- admin-only endpoints;
- error bodies and CORS.

## Run

```bash
./gradlew run
```

The server listens on `http://localhost:8080`. OTP codes and booking e-mails are not delivered:
they are logged by `notifications.sms` and `notifications.email`, so read the code from the console.

With Docker, build from the repository root:

```bash
docker build -f notemyshow-fake-server/Dockerfile -t notemyshow-fake .
```

```bash
docker run -p 8080:8080 notemyshow-fake
```

### Settings

| Variable | Default | Meaning |
|---|---|---|
| `SERVER_PORT` | `8080` | HTTP port |
| `JWT_SECRET` | the backend's local-dev secret | HS256 key, at least 32 bytes. Use the backend's value and tokens work on both |
| `ADMIN_EMAILS` | empty | Comma-separated e-mails that register as administrators |
| `SHOWS_ZONE` | `Asia/Kolkata` | Time zone that show dates are in |
| `PAYMENTS_TEST_MODE` | `true` | Allows the `simulate` endpoint |
| `CORS_ORIGINS` | `*` | Allowed origin patterns, comma-separated |
| `NMS_SEED_ENABLED` | `true` | Sample movies and theatres, plus a rolling week of shows (rolled every 6 hours) |

The token, OTP and seat-hold lifetimes match the backend's defaults:
- access token: 15 minutes;
- refresh token: 30 days;
- OTP: 5 minutes, with a 30-second resend wait;
- seat hold: 8 minutes.

## Point the apps at it

The apps use it the same way as the real backend: see "Demo data vs backend" in
[`../notemyshow-frontend/README.md`](../notemyshow-frontend/README.md). For example, on Desktop pass
`-Dnms.demo=false -Dnms.baseUrl=http://localhost:8080`.

## Test

```bash
./gradlew test
```

## What it does not do

- It keeps no data between restarts.
- It runs no Kafka or outbox, audit log, rate limiting or metrics.
- It does not call Stripe: only the simulated provider is wired.
