# NoteMyShow data model

Each service owns its data, and no service reads another's store.

| Store | Service | Data |
|---|---|---|
| Postgres `notemyshow_auth` | auth | `credentials` (email, BCrypt hash, roles, verified flags) |
| Redis | auth | `otp:challenge:{id}`: challenge JSON holding a **digest** of the code and attempts left. `otp:cooldown:{destination}` resend cooldown. `refresh:{digest}`: single-use refresh tokens |
| Postgres `notemyshow_users` | user | `user_profiles` |
| MongoDB `notemyshow_movies` | movie | `movies` |
| Postgres `notemyshow_theatres` | theatre | `theatres` (geo point, amenities) |
| MongoDB `notemyshow_theatres` | theatre | `screens`: seat layout template (`SeatLayoutDto` JSON) and sections |
| Postgres `notemyshow_shows` | show | `shows`. Ids are `theatre~screen~movie~date~slot` |
| MongoDB `notemyshow_shows` | show | `show_seat_maps`: the layout copied from the screen, `bookedSeats` (grown with `$addToSet`), `totalSeats`, `minPriceMinor` |
| Redis | show | `show:{showId}:seat:{seat}` → bookingId, with a TTL (the hold) |
| Cassandra `notemyshow_bookings` | booking | `bookings` (by id) and `bookings_by_user` (by user, newest first) |
| Postgres `notemyshow_payments` | payment | `payments`: one per booking, with the intent id, status and amount |
| Cassandra `notemyshow_notifications` | notification | `deliveries`: the delivery log |

Seat state is resolved in this order: unsellable in the layout → booked in the seat map → held in Redis → available.
