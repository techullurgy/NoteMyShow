# How a booking works

```
client ──POST /bookings──▶ booking ──lock seats──▶ show (Redis, Lua: all or nothing)
                              │ price with BookingPricing (common)
                              ├──create intent──▶ payment ──▶ Stripe
                              ◀── PENDING_PAYMENT + client secret (8 min hold)
client ──Stripe PaymentSheet──▶ Stripe ──webhook──▶ payment ──outcome──▶ booking
                                                        success: confirm seats ─▶ show (Mongo $addToSet)
                                                        seats lost: refund      ─▶ payment
                                                        failure: release seats  ─▶ show
                                               booking ──notify──▶ notification
client ──GET /bookings/{id} (polls)──▶ CONFIRMED | FAILED | EXPIRED
```

Every step that can fail has a compensation. Every call is idempotent on the booking id or the
payment intent id, so a webhook delivered twice is harmless. payment-service reports the outcome to
booking-service *before* it records the payment as settled, so a failed report is retried on the
next delivery of the same webhook.

See `README.md` for the architecture.
