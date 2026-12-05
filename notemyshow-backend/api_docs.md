# NoteMyShow API

The routes are defined once, in `notemyshow-common` (`ApiRoutes`). Errors share one shape, `ApiError`:
`{ code, message, fields }`. For example, `SEATS_UNAVAILABLE` lists the seats that were taken in `fields`.

Authentication: `Authorization: Bearer <access token>`, an HS256 JWT issued by auth-service with
issuer `notemyshow`.

## Public (through the gateway, `:8080`)

| Method | Path | Auth | Notes |
|---|---|---|---|
| POST | `/api/v1/auth/register` | – | Creates the credential and profile, then starts email verification |
| POST | `/api/v1/auth/login` | – | Email and password. An unverified email returns a verification challenge |
| POST | `/api/v1/auth/otp/request` | – | Phone OTP. Resends have a cooldown |
| POST | `/api/v1/auth/otp/verify` | – | Returns a session. Attempts are limited per challenge |
| POST | `/api/v1/auth/email/verification` | – | Sends an email code |
| POST | `/api/v1/auth/email/verify` | – | Returns a session |
| POST | `/api/v1/auth/refresh` | – | Rotates the refresh token (single use) |
| GET / PATCH | `/api/v1/users/me` | user | Profile |
| GET | `/api/v1/cities` | – | |
| GET | `/api/v1/movies?cityId=` | – | Now showing |
| GET | `/api/v1/movies/{movieId}` | – | |
| POST / PUT | `/api/v1/movies[/{movieId}]` | admin | |
| GET | `/api/v1/theatres?cityId=[&lat=&lng=]` | – | Sorted by distance from the city centre |
| GET | `/api/v1/theatres/{theatreId}` | – | |
| GET | `/api/v1/theatres/screens/{screenId}/layout` | – | |
| POST | `/api/v1/theatres`, `/api/v1/theatres/screens` | admin | Layouts are validated |
| GET | `/api/v1/shows/movie/{movieId}?cityId=&date=` | – | |
| GET | `/api/v1/shows/theatre/{theatreId}?date=` | – | |
| GET | `/api/v1/shows/{showId}/seats` | – | Held seats appear as booked |
| POST | `/api/v1/shows` | admin | |
| POST | `/api/v1/bookings` | user | `{ showId, seats }` → `PENDING_PAYMENT` with `payment` (client secret) |
| GET | `/api/v1/bookings`, `/api/v1/bookings/{bookingId}` | user | Owner only |
| POST | `/api/v1/bookings/{bookingId}/cancel` | user | Releases seats and cancels the intent |
| GET | `/api/v1/payments/booking/{bookingId}` | user | |
| POST | `/api/v1/payments/webhooks/stripe` | Stripe signature | |
| POST | `/api/v1/payments/intents/{id}/simulate` | user | Test mode only: `{ succeeded }` |

## Internal (`X-Internal-Token`, never routed by the gateway)

| Method | Path | Service |
|---|---|---|
| POST | `/internal/v1/shows/{showId}/seat-locks[/confirm\|/release]` | show |
| GET | `/internal/v1/shows/{showId}` | show |
| POST | `/internal/v1/payments/intents[/{id}/cancel\|/{id}/refund]` | payment |
| POST | `/internal/v1/bookings/payment-outcome` | booking |
| POST | `/internal/v1/notifications` | notification |
| POST | `/internal/v1/users`, `/internal/v1/users/{userId}/verified` | user |
| GET | `/internal/v1/users/{userId}` | user |
