# NoteMyShow Backend - Microservices API Documentation

Welcome to the NoteMyShow backend API documentation. This document describes the RESTful endpoints across all microservices in the NoteMyShow platform.

---

## 1. Overview & Standard Response Format

All microservices respond with a standardized JSON wrapper:

```json
{
  "success": true,
  "message": "Human readable status or confirmation message",
  "data": { ... }
}
```

### Standard Status Codes:
- `200 OK`: Request succeeded.
- `400 Bad Request`: Validation error or invalid payload format.
- `404 Not Found`: Resource requested does not exist.
- `500 Internal Server Error`: Server or unhandled exception.

---

## 2. Authentication Service (`auth-service`)

### 2.1 User Login
* **Endpoint:** `POST /api/v1/auth/login`
* **Description:** Authenticate user credentials and retrieve a JWT access token.

#### Request Body
```json
{
  "email": "john@example.com",
  "passwordHash": "hashed_password_string"
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": "usr_1001",
    "token": "jwt_mock_token_sample",
    "role": "CUSTOMER"
  }
}
```

---

## 3. User Service (`user-service`)

### 3.1 Create User Profile
* **Endpoint:** `POST /api/v1/users`
* **Description:** Register a new user in the system.

#### Request Body
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890"
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "User created",
  "data": {
    "id": "usr_1001",
    "name": "John Doe",
    "email": "john@example.com",
    "phoneNumber": "+1234567890"
  }
}
```

### 3.2 Get User Profile by ID
* **Endpoint:** `GET /api/v1/users/{id}`
* **Description:** Retrieve user details by unique User ID.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "User found",
  "data": {
    "id": "usr_1001",
    "name": "John Doe",
    "email": "john@example.com",
    "phoneNumber": "+1234567890"
  }
}
```

---

## 4. Movie Service (`movie-service`)

### 4.1 Create Movie
* **Endpoint:** `POST /api/v1/movies`
* **Description:** Add a new movie catalog item.

#### Request Body
```json
{
  "title": "Inception",
  "genre": "Sci-Fi",
  "language": "English",
  "durationMinutes": 148,
  "rating": 8.8
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Movie created",
  "data": {
    "id": "mov_1001",
    "title": "Inception",
    "genre": "Sci-Fi",
    "language": "English",
    "durationMinutes": 148,
    "rating": 8.8
  }
}
```

### 4.2 Get All Movies
* **Endpoint:** `GET /api/v1/movies`
* **Description:** Fetch the full list of available movies.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Movies retrieved",
  "data": [
    {
      "id": "mov_1001",
      "title": "Inception",
      "genre": "Sci-Fi",
      "language": "English",
      "durationMinutes": 148,
      "rating": 8.8
    }
  ]
}
```

### 4.3 Get Movie by ID
* **Endpoint:** `GET /api/v1/movies/{id}`
* **Description:** Retrieve details for a single movie by ID.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Movie found",
  "data": {
    "id": "mov_1001",
    "title": "Inception",
    "genre": "Sci-Fi",
    "language": "English",
    "durationMinutes": 148,
    "rating": 8.8
  }
}
```

---

## 5. Theatre Service (`theatre-service`)

### 5.1 Create Theatre
* **Endpoint:** `POST /api/v1/theatres`
* **Description:** Register a new cinema/theatre complex.

#### Request Body
```json
{
  "name": "PVR Cinemas",
  "city": "New York",
  "address": "Broadway 123",
  "totalScreens": 4
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Theatre created",
  "data": {
    "id": "th_2001",
    "name": "PVR Cinemas",
    "city": "New York",
    "address": "Broadway 123",
    "totalScreens": 4
  }
}
```

### 5.2 Get All Theatres
* **Endpoint:** `GET /api/v1/theatres`
* **Description:** Retrieve all registered theatres.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Theatres retrieved",
  "data": [
    {
      "id": "th_2001",
      "name": "PVR Cinemas",
      "city": "New York",
      "address": "Broadway 123",
      "totalScreens": 4
    }
  ]
}
```

### 5.3 Create Screen Layout
* **Endpoint:** `POST /api/v1/theatres/screens`
* **Description:** Define a screen and its seating layout grid.

#### Request Body
```json
{
  "theatreId": "th_2001",
  "name": "Screen 1 - IMAX",
  "totalRows": 10,
  "totalColumns": 12,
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

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Screen created with client-defined dimensions & layout",
  "data": {
    "id": "scr_101",
    "theatreId": "th_2001",
    "name": "Screen 1 - IMAX",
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
}
```

### 5.4 Get Screen Seat Layout
* **Endpoint:** `GET /api/v1/theatres/{id}/screens/{screenId}/layout`
* **Description:** Fetch the full seating grid layout for a specific screen.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Screen seat grid layout retrieved",
  "data": {
    "screenId": "scr_101",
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
}
```

---

## 6. Show Service (`show-service`)

### 6.1 Create Show Schedule
* **Endpoint:** `POST /api/v1/shows`
* **Description:** Schedule a movie screening at a specific theatre screen.

#### Request Body
```json
{
  "movieId": "mov_1001",
  "theatreId": "th_2001",
  "screenId": "scr_101",
  "startTime": "2026-08-12T19:00:00Z",
  "ticketPrice": 15.0
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Show created",
  "data": {
    "id": "sh_3001",
    "movieId": "mov_1001",
    "theatreId": "th_2001",
    "screenId": "scr_101",
    "startTime": "2026-08-12T19:00:00Z",
    "ticketPrice": 15.0
  }
}
```

### 6.2 Get Show by ID
* **Endpoint:** `GET /api/v1/shows/{id}`
* **Description:** Retrieve details for a single show.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Show found",
  "data": {
    "id": "sh_3001",
    "movieId": "mov_1001",
    "theatreId": "th_2001",
    "screenId": "scr_101",
    "startTime": "2026-08-12T19:00:00Z",
    "ticketPrice": 15.0
  }
}
```

### 6.3 Get Shows for a Movie
* **Endpoint:** `GET /api/v1/shows/movie/{movieId}`
* **Description:** Fetch all upcoming shows for a given movie ID.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Shows for movie retrieved",
  "data": [
    {
      "id": "sh_3001",
      "movieId": "mov_1001",
      "theatreId": "th_2001",
      "screenId": "scr_101",
      "startTime": "2026-08-12T19:00:00Z",
      "ticketPrice": 15.0
    }
  ]
}
```

### 6.4 Get Real-Time Per-Show Seat Layout (MongoDB + Redis)
* **Endpoint:** `GET /api/v1/shows/{id}/seat-layout`
* **Description:** Retrieve the real-time per-show seat layout grid, seat pricing, and live seat statuses (`AVAILABLE`, `LOCKED`, `BOOKED`) stored in Spring Data MongoDB.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Real-time per-show seat layout retrieved",
  "data": {
    "showId": "sh_3001",
    "movieId": "mov_1001",
    "theatreId": "th_2001",
    "screenId": "scr_101",
    "seats": [
      {
        "seatNumber": "A1",
        "rowName": "A",
        "columnNumber": 1,
        "gridRow": 0,
        "gridColumn": 0,
        "isAisleSpace": false,
        "category": "VIP",
        "price": 22.5,
        "status": "AVAILABLE",
        "lockedByBookingId": null
      }
    ]
  }
}
```


### 6.5 Lock Seats (Redis-backed Seat Lock)
* **Endpoint:** `POST /api/v1/shows/lock-seats`
* **Description:** Temporarily lock seat selection in Redis cache for a booking.

#### Request Body
```json
{
  "bookingId": "bk_5001",
  "showId": "sh_3001",
  "seatNumbers": ["A1", "A2"]
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Seats locked successfully",
  "data": {
    "bookingId": "bk_5001",
    "showId": "sh_3001",
    "seatNumbers": ["A1", "A2"]
  }
}
```

### 6.6 Unlock Seats
* **Endpoint:** `POST /api/v1/shows/unlock-seats`
* **Description:** Release locked seats upon booking cancellation or timeout.

#### Request Body
```json
{
  "bookingId": "bk_5001",
  "showId": "sh_3001",
  "seatNumbers": ["A1", "A2"]
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Seats unlocked",
  "data": true
}
```

---

## 7. Booking Service (`booking-service`)

### 7.1 Create Booking (SAGA Orchestrator Flow)
* **Endpoint:** `POST /api/v1/bookings`
* **Description:** Orchestrates seat reservation and payment authorization across show and payment microservices.

#### Request Body
```json
{
  "userId": "usr_1001",
  "showId": "sh_3001",
  "seatNumbers": ["A1", "A2"],
  "totalAmount": 60.0
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Booking created via Live RestClient SAGA Orchestration",
  "data": {
    "id": "bk_5001",
    "userId": "usr_1001",
    "showId": "sh_3001",
    "seatNumbers": ["A1", "A2"],
    "totalAmount": 60.0,
    "status": "CONFIRMED"
  }
}
```

### 7.2 Get Booking by ID
* **Endpoint:** `GET /api/v1/bookings/{id}`
* **Description:** Fetch booking details by booking ID.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Booking details retrieved",
  "data": {
    "id": "bk_5001",
    "userId": "usr_1001",
    "showId": "sh_3001",
    "seatNumbers": ["A1", "A2"],
    "totalAmount": 60.0,
    "status": "CONFIRMED"
  }
}
```

### 7.3 Get Bookings by User ID
* **Endpoint:** `GET /api/v1/bookings/user/{userId}`
* **Description:** List all historical and active bookings for a user.

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "User bookings retrieved",
  "data": [
    {
      "id": "bk_5001",
      "userId": "usr_1001",
      "showId": "sh_3001",
      "seatNumbers": ["A1", "A2"],
      "totalAmount": 60.0,
      "status": "CONFIRMED"
    }
  ]
}
```

---

## 8. Payment Service (`payment-service`)

### 8.1 Initiate Payment (Stripe SDK Integration)
* **Endpoint:** `POST /api/v1/payments/initiate`
* **Description:** Initiate payment intent with Stripe SDK and log payment entity.

#### Request Body
```json
{
  "bookingId": "bk_5001",
  "userId": "usr_1001",
  "amount": 60.0,
  "currency": "USD"
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Stripe SDK PaymentIntent initialized",
  "data": {
    "bookingId": "bk_5001",
    "paymentId": "pay_7001",
    "transactionId": "pi_stripe_live_123456789",
    "amount": 60.0
  }
}
```

### 8.2 Stripe Webhook
* **Endpoint:** `POST /api/v1/payments/stripe/webhook`
* **Description:** Webhook listener for Stripe payment status event updates.
* **Headers:** `Stripe-Signature: <stripe_webhook_signature>` (optional/verified)

#### Request Body
```json
{
  "type": "payment_intent.succeeded",
  "paymentIntentId": "pi_stripe_live_123456789",
  "status": "succeeded"
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Stripe Webhook signature verified and event processed",
  "data": "PROCESSED"
}
```

---

## 9. Notification Service (`notification-service`)

### 9.1 Send Ticket Notification
* **Endpoint:** `POST /api/v1/notifications/send-ticket`
* **Description:** Send ticket confirmation via Email and SMS.

#### Request Body
```json
{
  "bookingId": "bk_5001",
  "userId": "usr_1001",
  "movieTitle": "Inception",
  "showTime": "2026-08-12T19:00:00Z",
  "seatNumbers": ["A1", "A2"],
  "totalAmount": 60.0
}
```

#### Response Body (`200 OK`)
```json
{
  "success": true,
  "message": "Ticket Confirmation SMS & Email sent to user usr_1001 for booking bk_5001 (Inception)",
  "data": "DISPATCHED"
}
```
