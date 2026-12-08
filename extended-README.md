# NoteMyShow (BookMyShow Clone) — Enterprise Multiplatform Microservices Platform

[![Build & Publish](https://github.com/notemyshow/notemyshow/actions/workflows/build-and-publish.yaml/badge.svg)](https://github.com/notemyshow/notemyshow/actions/workflows/build-and-publish.yaml)
[![AWS Infrastructure](https://github.com/notemyshow/notemyshow/actions/workflows/aws-terraform-apply.yml/badge.svg)](https://github.com/notemyshow/notemyshow/actions/workflows/aws-terraform-apply.yml)
[![GCP Infrastructure](https://github.com/notemyshow/notemyshow/actions/workflows/gcp-terraform-apply.yml/badge.svg)](https://github.com/notemyshow/notemyshow/actions/workflows/gcp-terraform-apply.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

**NoteMyShow** is an enterprise-grade, end-to-end movie ticket booking platform modeled after BookMyShow. The system is engineered around three core pillars, receiving equal weight and architectural rigor:

1. **Frontend**: A **Compose Multiplatform (CMP)** cross-platform mobile application targeting **Android** and **iOS** from a single Kotlin codebase.
2. **Backend**: A resilient **Spring Boot Microservices** architecture utilizing polyglot persistence (PostgreSQL, MongoDB, Redis), distributed transaction management (SAGA pattern), and Redis-backed seat locking.
3. **Deployments**: Infrastructure as Code (**Terraform**) and GitOps (**ArgoCD** & **Helm**) for automated deployment on **AWS EKS** and **GCP GKE** via **GitHub Actions** workflows.

---

## High-Level Platform Architecture

```mermaid
graph TD
    subgraph Mobile Clients (Compose Multiplatform)
        Android[Android App - Compose Multiplatform]
        iOS[iOS App - Compose Multiplatform]
    end

    subgraph Edge & Ingress Layer
        Nginx[NGINX Ingress / LoadBalancer]
        Gateway[Spring Cloud Gateway Service :8080]
    end

    subgraph Backend Microservices Tier
        Auth[auth-service :8081]
        User[user-service :8082]
        Movie[movie-service :8083]
        Theatre[theatre-service :8084]
        Show[show-service :8085]
        Booking[booking-service :8086]
        Payment[payment-service :8087]
        Notif[notification-service :8088]
    end

    subgraph Polyglot Data & Caching Tier
        Postgres[(PostgreSQL RDBMS)]
        Mongo[(MongoDB BSON Document Store)]
        Redis[(Redis Seat Lock & Cache)]
        Caffeine[Caffeine L1 Cache]
    end

    subgraph External Infrastructure & Integrations
        Stripe[Stripe API / Webhooks]
        ArgoCD[ArgoCD GitOps Engine]
        Cloud[Cloud Provider: AWS EKS / GCP GKE]
    end

    Android --> Gateway
    iOS --> Gateway
    Nginx --> Gateway

    Gateway --> Auth
    Gateway --> User
    Gateway --> Movie
    Gateway --> Theatre
    Gateway --> Show
    Gateway --> Booking
    Gateway --> Payment
    Gateway --> Notif

    User --> Postgres
    Movie --> Postgres
    Movie --> Caffeine
    Theatre --> Postgres
    Theatre --> Mongo
    Show --> Postgres
    Show --> Mongo
    Show --> Redis
    Booking --> Postgres
    Payment --> Postgres
    Payment --> Stripe
    Notif --> Postgres

    ArgoCD -->|Syncs Helm Manifests| Cloud
```

---

## Executive Summary & Tri-Pillar Balance

| Architectural Pillar | Primary Technology | Key Technical Capabilities |
| :--- | :--- | :--- |
| **Frontend** | Compose Multiplatform (Android & iOS) | Shared UI & business logic in Kotlin, MVI architecture, Ktor HTTP client, interactive 2D canvas seat layout grid, Stripe Mobile SDK bindings, local token/ticket persistence. |
| **Backend** | Spring Boot Microservices | Polyglot persistence (PostgreSQL + MongoDB + Redis), SAGA distributed transaction orchestrator for ticket bookings, distributed seat locking with TTL, Stripe webhook verification. |
| **Deployments** | Kubernetes, Helm, ArgoCD, Terraform | Modular Terraform for AWS EKS & GCP GKE, private subnet node isolation, GitOps continuous delivery with ArgoCD, fully automated GitHub Actions CI/CD pipelines. |

---

# Part I: Frontend Architecture — Compose Multiplatform (Android & iOS)

The frontend of **NoteMyShow** is built as a single, unified **Compose Multiplatform (CMP)** application using Kotlin Multiplatform (KMP). It delivers native user experiences on both **Android** and **iOS** while sharing UI code, state management, domain logic, data repositories, and network infrastructure.

### 1. Kotlin Multiplatform Target & Compilation Specifications

| Target Target Name | Gradle Target DSL | Target Platform & Compiler | Output Artifact | Engine / Backend |
| :--- | :--- | :--- | :--- | :--- |
| **Android App** | `androidTarget()` | Android / Kotlin JVM Compiler | `.apk` / `.aab` | Jetpack Compose / Android SurfaceView |
| **iOS ARM64 (Device)** | `iosArm64()` | iOS / Kotlin Native LLVM Compiler | `.framework` (xcframework) | Compose for iOS / Skiko Metal Renderer |
| **iOS Simulator ARM64**| `iosSimulatorArm64()` | macOS Apple Silicon / Native LLVM | `.framework` (xcframework) | Compose for iOS / Skiko Metal Renderer |
| **iOS Simulator x64** | `iosX64()` | macOS Intel / Native LLVM Compiler | `.framework` (xcframework) | Compose for iOS / Skiko Metal Renderer |
| **Shared Common** | `commonMain` | Multiplatform Intermediate AST | KLIB (Kotlin Library) | Shared Compose Foundation & Coroutines |

---

### 2. Frontend Layering & Architecture Specifications

- **UI & Presentation Layer**: Written entirely in declarative Jetpack Compose / Compose Multiplatform syntax. Screen components interact strictly with MVI ViewModels, rendering immutable `ScreenState` objects and consuming `SharedFlow` single-event side effects.
- **Rendering Pipeline (Skiko Metal vs SurfaceView)**: On Android, Compose renders directly onto the native Android Window Surface. On iOS, Compose Multiplatform uses Skiko (Skia for Kotlin) to bind directly to Apple's **Metal** rendering API via `CAMetalLayer`, achieving 60/120 FPS fluid rendering.
- **Domain Layer**: Contains pure, platform-agnostic business use cases (e.g., `LockSeatsUseCase`, `ProcessBookingUseCase`, `FilterMoviesUseCase`) without framework dependencies.
- **Data & Repository Layer**: Handles remote data fetching via Ktor Client, local token persistence via SQLDelight/Settings, and DTO-to-Domain entity mapping using `kotlinx.serialization`.
- **Platform Interop Abstraction Layer**: Utilizes Kotlin's `expect` / `actual` mechanism to bind native platform capabilities (Stripe Payment Sheet, Biometric FaceID/TouchID, Haptic Feedback engines) seamlessly into common code.

---

### 3. Frontend Technology Stack Specifications

| Component | Library / Framework | Technical Purpose & Config |
| :--- | :--- | :--- |
| **UI Framework** | Compose Multiplatform (`1.6+`) | Declarative cross-platform UI engine shared across Android and iOS targets. |
| **Language** | Kotlin (`1.9.20+`) | Core language for shared logic, domain models, state engines, and UI layouts. |
| **Architecture** | MVI / Clean Architecture | Unidirectional data flow using Kotlin Coroutines (`StateFlow` & `SharedFlow`). |
| **HTTP Network Client** | Ktor Client (`2.3+`) | Multiplatform async HTTP engine (`OkHttp` for Android, `Darwin` for iOS). |
| **Serialization** | `kotlinx.serialization` | High-performance JSON parser for backend REST DTO payloads. |
| **Local Persistence** | SQLDelight / Settings | Cross-platform encrypted key-value & SQLite storage for tokens and profiles. |
| **Image Pipeline** | Kamel / Coil Multiplatform | Asynchronous cross-platform image loader with memory/disk caching. |
| **Navigation Engine** | Voyager / Decompose | Multiplatform stack navigation with lifecycle handling, state saving, and tab bars. |

---

### 4. State Management & MVI Pattern Workflow

The frontend enforces strict MVI mechanics to guarantee deterministic state flow across platform targets:

```mermaid
graph LR
    UserAction([User Interaction]) -->|Dispatches Intent| ViewModel[MVI ViewModel]
    ViewModel -->|Executes| UseCase[Domain UseCase]
    UseCase -->|Invokes| Repository[Ktor Repository]
    Repository -->|Emits Data| Reducer[State Reducer]
    Reducer -->|Updates| State[StateFlow<ScreenState>]
    State -->|Renders UI| ComposeScreen[Compose UI View]
    ViewModel -->|Fires| Effect[SharedFlow<SingleEffect>]
    Effect -->|Shows Toast / Navigates| ComposeScreen
```

#### MVI Component Contract Specification:
```kotlin
// 1. Immutable State Definition
data class SeatSelectionState(
    val showId: String = "",
    val seatGrid: ScreenSeatGrid? = null,
    val selectedSeatNumbers: Set<String> = emptySet(),
    val totalAmount: Double = 0.0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

// 2. User Intents
sealed interface SeatSelectionIntent {
    data class LoadSeatLayout(val showId: String) : SeatSelectionIntent
    data class ToggleSeat(val seatNumber: String) : SeatSelectionIntent
    data object ConfirmSeatLock : SeatSelectionIntent
}

// 3. Single Side Effects
sealed interface SeatSelectionEffect {
    data class NavigateToCheckout(val bookingId: String) : SeatSelectionEffect
    data class ShowToast(val message: String) : SeatSelectionEffect
}
```

---

### 5. Interactive 2D Seat Selection Grid Component

The seat layout canvas is engineered as a high-performance Compose Canvas component supporting smooth multi-touch gestures:

```kotlin
@Composable
fun InteractiveSeatGrid(
    seatLayout: ShowSeatLayoutDto,
    selectedSeats: Set<String>,
    onSeatToggled: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.8f, 3.0f)
                    offset += pan
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            translate(left = offset.x, top = offset.y) {
                scale(scale, scale) {
                    drawSeatMatrix(
                        grid = seatLayout.seatGrid,
                        selectedSeats = selectedSeats,
                        onSeatClick = onSeatToggled
                    )
                }
            }
        }
    }
}
```

---

### 6. Platform-Specific Integration (`expect` / `actual`)

#### Platform Abstraction (`commonMain`):
```kotlin
// commonMain/kotlin/com/notemyshow/platform/StripeLauncher.kt
expect class StripeLauncher {
    fun launchPaymentSheet(
        paymentIntentClientSecret: String,
        onResult: (PaymentResult) -> Unit
    )
}

sealed interface PaymentResult {
    data object Completed : PaymentResult
    data class Failed(val error: String) : PaymentResult
    data object Canceled : PaymentResult
}
```

#### Android Implementation (`androidMain`):
```kotlin
// androidMain/kotlin/com/notemyshow/platform/StripeLauncher.kt
actual class StripeLauncher(private val activity: ComponentActivity) {
    actual fun launchPaymentSheet(
        paymentIntentClientSecret: String,
        onResult: (PaymentResult) -> Unit
    ) {
        // Interops with com.stripe.android.paymentsheet.PaymentSheet
    }
}
```

#### iOS Implementation (`iosMain`):
```kotlin
// iosMain/kotlin/com/notemyshow/platform/StripeLauncher.kt
actual class StripeLauncher {
    actual fun launchPaymentSheet(
        paymentIntentClientSecret: String,
        onResult: (PaymentResult) -> Unit
    ) {
        // Interops with Objective-C / Swift Stripe iOS SDK bindings
    }
}
```

---

### 7. Building & Running the Frontend

#### Android App:
```bash
# Build Android Debug APK
cd notemyshow-frontend
./gradlew :androidApp:assembleDebug

# Run on connected Android Emulator or Device
./gradlew :androidApp:installDebug
```

#### iOS App:
```bash
# Compile shared Kotlin framework for iOS target
./gradlew :shared:embedAndSignAppleFrameworkForXcode

# Open iOS project in Xcode
open iosApp/iosApp.xcodeproj
```

---

# Part II: Backend Architecture — Spring Boot Microservices

The backend of **NoteMyShow** is designed as a distributed, highly scalable **Spring Boot Microservices** ecosystem. It features polyglot persistence, centralized edge routing, event-driven compensation transactions (SAGA), and real-time distributed seat locking.

### 1. Microservices Ecosystem & Protocol Specifications

| Microservice Name | Server Port | Storage Engine | Ingress Visibility | Primary Protocol & Responsibilities |
| :--- | :--- | :--- | :--- | :--- |
| **`gateway-service`** | `8080` | Memory Routing Table | External LoadBalancer | HTTP/1.1 REST Gateway, Netty Reactive Engine, JWT validation, SSL termination. |
| **`auth-service`** | `8081` | PostgreSQL (`users`) | Internal Private Subnet | HTTP REST, Spring Security, BCrypt password hashing, JWT token generation & claims. |
| **`user-service`** | `8082` | PostgreSQL (`users`) | Internal Private Subnet | HTTP REST, User account profile CRUD, contact preferences management. |
| **`movie-service`** | `8083` | PostgreSQL (`movies`) + Caffeine | Internal Private Subnet | HTTP REST, Movie catalog index, multi-attribute filter queries, L1 Caffeine caching. |
| **`theatre-service`** | `8084` | PostgreSQL (`theatres`) + MongoDB | Internal Private Subnet | HTTP REST, Cinema complex metadata (Postgres) and physical screen BSON templates (MongoDB). |
| **`show-service`** | `8085` | PostgreSQL (`shows`) + MongoDB + Redis | Internal Private Subnet | HTTP REST, Screening timetable, per-show MongoDB seat layout, atomic Redis seat locks (`SETNX`). |
| **`booking-service`** | `8086` | PostgreSQL (`bookings`) | Internal Private Subnet | HTTP REST, SAGA Orchestrator executing multi-stage booking state machine & compensations. |
| **`payment-service`** | `8087` | PostgreSQL (`payments`) + Stripe | Internal & Public Webhook | HTTP REST, Stripe PaymentIntent creation, HMAC webhook signature verification. |
| **`notification-service`**| `8088` | PostgreSQL (`notifications`) | Internal Private Subnet | HTTP REST, Async event listener, ticket PDF generation, SMS/Email dispatch. |
| **`common`** | N/A | Shared Library Jar | N/A | Java/Kotlin class library containing DTOs, global error handlers, SAGA state events. |

---

### 2. Polyglot Persistence & Data Storage Strategy

NoteMyShow leverages the **Database-per-Service** pattern, picking the specialized database engine optimal for each domain requirement:

```mermaid
graph TD
    subgraph PostgreSQL (RDBMS)
        UsersTable[(users table)]
        MoviesTable[(movies table)]
        TheatresTable[(theatres table)]
        ShowsTable[(shows table)]
        BookingsTable[(bookings table)]
        PaymentsTable[(payments table)]
    end

    subgraph MongoDB (NoSQL Document Store)
        ScreensColl[(screens collection)]
        ShowSeatLayoutsColl[(show_seat_layouts collection)]
    end

    subgraph Redis (In-Memory Key-Value Store)
        SeatLocks[(Redis Key Locks with TTL)]
    end

    subgraph Caffeine (In-Memory L1 Cache)
        MovieCache[(Movie Query Cache)]
    end
```

#### Technical Persistence Details:
1. **Relational Tier (PostgreSQL / H2)**: Stores structured, ACID-compliant entities (`users`, `movies`, `theatres`, `shows`, `bookings`, `payments`). All primary keys are application-generated UUID strings (`UUID.randomUUID().toString()`).
2. **Document Tier (Spring Data MongoDB)**: Stores complex nested grid matrices (`ScreenSeatGrid`) for screen templates and per-show seat layouts (`show_seat_layouts`) directly as BSON documents.
3. **In-Memory Concurrency Tier (Redis)**: Implements transient, atomic seat locks (`SETNX`) with explicit Time-To-Live (TTL) expiration (10 minutes) to eliminate double-booking race conditions.
4. **Application Cache Tier (Caffeine)**: Local in-memory caching for read-heavy, low-frequency mutation data like movie listings and genre collections.

---

### 3. Database Entity Schemas

#### 3.1 Relational Schemas (PostgreSQL)

##### `users` Table:
```sql
CREATE TABLE users (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(255) NOT NULL
);
```

##### `movies` Table:
```sql
CREATE TABLE movies (
    id VARCHAR(255) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    genre VARCHAR(255) NOT NULL,
    language VARCHAR(255) NOT NULL,
    duration_minutes INT NOT NULL,
    rating DOUBLE PRECISION NOT NULL
);
```

##### `theatres` Table:
```sql
CREATE TABLE theatres (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    total_screens INT NOT NULL
);
```

##### `shows` Table:
```sql
CREATE TABLE shows (
    id VARCHAR(255) PRIMARY KEY,
    movie_id VARCHAR(255) NOT NULL,
    theatre_id VARCHAR(255) NOT NULL,
    screen_id VARCHAR(255) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    ticket_price DOUBLE PRECISION NOT NULL
);
```

##### `bookings` Table:
```sql
CREATE TABLE bookings (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    show_id VARCHAR(255) NOT NULL,
    seat_numbers VARCHAR(1000) NOT NULL, -- Comma-separated (e.g. "A1,A2")
    total_amount DOUBLE PRECISION NOT NULL,
    status VARCHAR(50) NOT NULL,          -- PENDING, CONFIRMED, CANCELLED
    created_at TIMESTAMP NOT NULL
);
```

##### `payments` Table:
```sql
CREATE TABLE payments (
    id VARCHAR(255) PRIMARY KEY,
    booking_id VARCHAR(255) NOT NULL,
    stripe_payment_intent_id VARCHAR(255) NOT NULL,
    amount DOUBLE PRECISION NOT NULL,
    currency VARCHAR(10) NOT NULL,
    status VARCHAR(50) NOT NULL           -- INITIATED, SUCCESS, FAILED
);
```

---

#### 3.2 NoSQL Schemas (Spring Data MongoDB)

##### `screens` Collection:
```json
{
  "_id": "screen_9001",
  "theatreId": "th_5001",
  "name": "Screen 1 - AUDI 4D",
  "totalSeats": 120,
  "seatGrid": {
    "rows": 10,
    "columns": 12,
    "seats": [
      {
        "seatNumber": "A1",
        "row": "A",
        "column": 1,
        "category": "VIP",
        "type": "BOOKABLE"
      },
      {
        "seatNumber": "A2",
        "row": "A",
        "column": 2,
        "category": "VIP",
        "type": "AISLE"
      }
    ]
  }
}
```

##### `show_seat_layouts` Collection:
```json
{
  "_id": "layout_show_7001",
  "showId": "show_7001",
  "seatGrid": {
    "rows": 10,
    "columns": 12,
    "seats": [
      {
        "seatNumber": "A1",
        "row": "A",
        "column": 1,
        "category": "VIP",
        "status": "AVAILABLE",
        "price": 25.0
      },
      {
        "seatNumber": "A2",
        "row": "A",
        "column": 2,
        "category": "VIP",
        "status": "LOCKED",
        "price": 25.0
      }
    ]
  }
}
```

---

### 4. Distributed Seat Locking Mechanism (Redis)

To prevent double bookings during high-demand movie ticket sales, `show-service` utilizes an atomic Redis seat locking strategy:

```mermaid
sequenceDiagram
    autonumber
    Client ->> ShowService: POST /api/v1/shows/{id}/seats/lock (Seat "A1")
    ShowService ->> Redis: SETNX show:7001:seat:A1 "usr_1001" EX 600
    alt Lock Acquired (Redis returned 1)
        Redis -->> ShowService: Key Set Successfully (OK)
        ShowService ->> MongoDB: Update seat status to LOCKED
        ShowService -->> Client: 200 OK (Seat Locked for 10 Minutes)
    else Lock Collision (Redis returned 0)
        Redis -->> ShowService: Key already exists
        ShowService -->> Client: 409 Conflict (Seat already locked by another user)
    end
```

#### Lock Implementation Code Specification:
```java
public boolean acquireSeatLock(String showId, String seatNumber, String userId) {
    String lockKey = String.format("show:%s:seat:%s", showId, seatNumber);
    // Atomic SETNX with 10-minute (600 seconds) Expiration
    Boolean success = redisTemplate.opsForValue()
        .setIfAbsent(lockKey, userId, Duration.ofMinutes(10));
    return Boolean.TRUE.equals(success);
}

public void releaseSeatLock(String showId, String seatNumber) {
    String lockKey = String.format("show:%s:seat:%s", showId, seatNumber);
    redisTemplate.delete(lockKey);
}
```

---

### 5. SAGA Distributed Transaction Workflow (Booking Flow)

Ticket booking involves multi-microservice state transitions. The `booking-service` acts as the **SAGA Orchestrator**, ensuring strict consistency with automated rollbacks upon failure:

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Booking as booking-service
    participant Show as show-service
    participant Redis as Redis Cache
    participant Payment as payment-service
    participant Stripe as Stripe API
    participant Notif as notification-service

    User ->> Booking: POST /api/v1/bookings (ShowId, Seats: ["A1", "A2"])
    Booking ->> Booking: Save Booking (Status: PENDING)
    
    Booking ->> Show: Lock Seats Request
    Show ->> Redis: SETNX show:7001:seat:A1 & A2
    alt Seat Lock Fails
        Redis -->> Show: Lock Failed
        Show -->> Booking: 409 Seat Lock Failed
        Booking ->> Booking: Update Status to CANCELLED
        Booking -->> User: 409 Conflict (Seats Unavailable)
    else Seat Lock Succeeds
        Show -->> Booking: Seats Locked (TTL: 10 mins)
        Booking ->> Payment: Create Stripe PaymentIntent
        Payment ->> Stripe: POST /v1/payment_intents
        Stripe -->> Payment: Client Secret Returned
        Payment -->> Booking: PaymentIntent Created
        Booking -->> User: 200 OK (Booking Pending, Return ClientSecret)
    end

    note over User, Stripe: User Completes Payment on Mobile App via Stripe SDK

    Stripe ->> Payment: Webhook: payment_intent.succeeded
    Payment ->> Booking: Notify Payment Success
    Booking ->> Show: Confirm Seat Booking (Mark BOOKED in Mongo)
    Show ->> Redis: DEL show:7001:seat:A1 & A2 (Release Locks)
    Booking ->> Booking: Update Status to CONFIRMED
    Booking ->> Notif: Dispatch Ticket Notification Event
    Notif -->> User: Send SMS & Email Ticket Receipt
```

---

### 6. Backend API Reference

#### Standard Response Format:
```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": { ... }
}
```

#### Core Endpoints Summary:

| Service | Endpoint | Method | Description |
| :--- | :--- | :--- | :--- |
| **`auth-service`** | `/api/v1/auth/login` | `POST` | Authenticate credentials and receive JWT token. |
| **`user-service`** | `/api/v1/users` | `POST` | Register a new user profile. |
| **`user-service`** | `/api/v1/users/{id}` | `GET` | Retrieve user details by ID. |
| **`movie-service`**| `/api/v1/movies` | `POST` | Add a new movie to catalog (Admin). |
| **`movie-service`**| `/api/v1/movies` | `GET` | List all active movies (Cached). |
| **`movie-service`**| `/api/v1/movies/{id}` | `GET` | Get details for specific movie. |
| **`theatre-service`**| `/api/v1/theatres` | `POST` | Register a new theatre complex. |
| **`theatre-service`**| `/api/v1/theatres/screens` | `POST` | Save physical screen grid template (MongoDB). |
| **`show-service`** | `/api/v1/shows` | `POST` | Schedule movie screening & initialize seat layout. |
| **`show-service`** | `/api/v1/shows/movie/{movieId}`| `GET` | List all upcoming shows for a movie. |
| **`show-service`** | `/api/v1/shows/{id}/seats` | `GET` | Get real-time seat matrix status. |
| **`show-service`** | `/api/v1/shows/{id}/seats/lock`| `POST` | Atomic Redis lock for selected seats. |
| **`booking-service`**| `/api/v1/bookings` | `POST` | Initiate SAGA booking process. |
| **`booking-service`**| `/api/v1/bookings/{id}` | `GET` | Check status of a booking. |
| **`payment-service`**| `/api/v1/payments/create-intent`| `POST` | Create Stripe PaymentIntent payload. |
| **`payment-service`**| `/api/v1/payments/webhook` | `POST` | Stripe Webhook event receiver. |

---

### 7. Running Backend Locally with Docker Compose

```bash
cd notemyshow-backend

# Option A: Build and launch full environment (Databases + Services)
docker-compose up --build -d

# Option B: Launch local database infrastructure only (Postgres, Mongo, Redis)
cd docker-composes
docker-compose -f docker-compose-infra.yml up -d

# Run microservices via Gradle
cd ..
./gradlew bootRun
```

---

# Part III: Deployments, Infrastructure & DevOps (AWS & GCP)

The deployment infrastructure for **NoteMyShow** is designed for high availability, security, and automated GitOps continuous deployment across both **AWS (EKS)** and **GCP (GKE)**.

### 1. Cloud Infrastructure Comparison & Specifications Matrix

| Infrastructure Dimension | AWS EKS Technical Implementation | GCP GKE Technical Implementation |
| :--- | :--- | :--- |
| **Control Plane** | Managed AWS EKS Control Plane (`v1.28`) | Managed GKE Private Cluster (`v1.28`) |
| **Worker Nodes** | AWS Auto Scaling Group (`t3.medium` EC2) | GKE Managed Node Pool (`e2-standard-2`) |
| **Network Isolation** | VPC with Multi-AZ Public/Private Subnets | Private Subnetwork (`10.10.0.0/24`) with Pod/Service Alias CIDRs |
| **Ingress LoadBalancer** | NGINX LoadBalancer Binding (`8080`) | NGINX Ingress Controller (`LoadBalancer` External IP) |
| **Terraform State Store** | AWS S3 Bucket (`notemyshow-tf-state-aws`) | GCS Bucket (`notemyshow-tf-state-gcp`) |
| **State Lock Engine** | AWS DynamoDB (`notemyshow-tf-locks-aws`) | GCS Native Object Lock Mechanism |
| **IAM Security Model** | EKS OIDC Role Mapping (IRSA) | GKE Workload Identity Bindings |
| **GitOps Engine** | ArgoCD Helm Controller (`v2.9+`) | ArgoCD Helm Controller (`v2.9+`) |

---

### 2. Infrastructure as Code (Terraform) Technical Specifications

#### AWS Infrastructure Provisioning:
- **State Storage & Lock Setup**: Configured via S3 remote backend with server-side AES256 encryption (`aws_s3_bucket_server_side_encryption_configuration`) and DynamoDB state lock table with `LockID` primary key.
- **Network Topology**: Provisions 1 VPC with 2 Availability Zone Public Subnets, Internet Gateway (IGW), Route Tables, and EKS Security Groups allowing port 80/443 ingress.
- **Compute Cluster**: Deploys AWS EKS Cluster with managed node group running Amazon Linux 2 AMI, configured with auto-scaling bounds (`min_size = 2`, `max_size = 5`, `desired_size = 3`).

#### GCP Infrastructure Provisioning:
- **State Storage Setup**: Configured via Google Cloud Storage (GCS) backend with uniform bucket-level access and public access prevention enabled.
- **Network Topology**: Provisions GCP VPC Network (`auto_create_subnetworks = false`), Subnetwork (`10.10.0.0/24`), Secondary Pod Alias Range (`10.20.0.0/16`), and Secondary Service Alias Range (`10.30.0.0/16`).
- **Compute Cluster**: Deploys GKE Private Cluster (`enable_private_nodes = true`, `master_ipv4_cidr_block = "172.16.0.0/28"`), disabling legacy ABAC and enabling GCP Workload Identity.

---

### 3. Kubernetes Helm Chart Architecture Specifications

The platform microservices and stateful data tiers are packaged into a single unified Helm chart (`notemyshow-deployments/kubernetes/helm`):

```yaml
# values.yaml Technical Configuration Excerpt
global:
  environment: production
  domain: notemyshow.internal

databases:
  postgres:
    enabled: true
    replicaCount: 1
    storageSize: 10Gi
  mongodb:
    enabled: true
    replicaCount: 1
    storageSize: 10Gi
  redis:
    enabled: true
    replicaCount: 1

microservices:
  gatewayService:
    replicaCount: 2
    port: 8080
  authService:
    replicaCount: 2
    port: 8081
  bookingService:
    replicaCount: 3
    port: 8086
```

---

### 4. GitOps Continuous Delivery with ArgoCD

ArgoCD maintains continuous synchronization between the `main` git branch and the live Kubernetes cluster state:

```yaml
# notemyshow-deployments/kubernetes/argocd/application.yaml
apiVersion: argoproj.io/v1alpha1
kind: Application
metadata:
  name: notemyshow-platform
  namespace: argocd
spec:
  project: default
  source:
    repoURL: 'https://github.com/notemyshow/notemyshow.git'
    targetRevision: HEAD
    path: notemyshow-deployments/kubernetes/helm
  destination:
    server: 'https://kubernetes.default.svc'
    namespace: notemyshow
  syncPolicy:
    automated:
      prune: true
      selfHeal: true
```

---

### 5. Automated CI/CD GitHub Actions Workflows

The repository incorporates 9 automated GitHub Actions pipeline specifications:

| Workflow Name | Trigger Event | Runner Platform | Primary Action & Artifacts Generated |
| :--- | :--- | :--- | :--- |
| **`build-and-publish.yaml`** | `push` to `main` | `ubuntu-latest` | Compiles CMP Android APK, builds 8 Docker microservice container images, pushes to registry. |
| **`aws-bootstrap-terraform-apply.yml`** | `workflow_dispatch` | `ubuntu-latest` | Executes Terraform apply for AWS S3 remote state bucket and DynamoDB lock table. |
| **`aws-bootstrap-terraform-destroy.yml`**| `workflow_dispatch` | `ubuntu-latest` | Destroys AWS S3 state storage and DynamoDB lock table. |
| **`aws-terraform-apply.yml`** | `workflow_dispatch` | `ubuntu-latest` | Provisions AWS EKS Cluster, node groups, and triggers ArgoCD Helm synchronization. |
| **`aws-terraform-destroy.yml`** | `workflow_dispatch` | `ubuntu-latest` | Tears down AWS EKS Cluster and associated VPC resources. |
| **`gcp-bootstrap-terraform-apply.yml`** | `workflow_dispatch` | `ubuntu-latest` | Executes Terraform apply for GCP GCS remote state storage bucket. |
| **`gcp-bootstrap-terraform-destroy.yml`**| `workflow_dispatch` | `ubuntu-latest` | Destroys GCP GCS state bucket infrastructure. |
| **`gcp-terraform-apply.yml`** | `workflow_dispatch` | `ubuntu-latest` | Provisions GCP GKE Private Cluster, subnets, and syncs ArgoCD deployment. |
| **`gcp-terraform-destroy.yml`** | `workflow_dispatch` | `ubuntu-latest` | Tears down GCP GKE Cluster and VPC networks. |

---

### 6. Step-by-Step Infrastructure Deployment Guide

#### 6.1 AWS EKS Deployment

##### Step 1: Bootstrap AWS Remote State Storage
```bash
cd notemyshow-deployments/kubernetes/init-terraform-aws
terraform init
terraform apply -auto-approve
```

##### Step 2: Provision EKS Cluster
```bash
cd ../terraform-aws
terraform init
terraform apply -auto-approve
```

##### Step 3: Configure Kubeconfig & Install Helm Chart
```bash
# Update local kubeconfig for EKS
aws eks update-kubeconfig --name notemyshow-eks --region us-east-1

# Deploy ArgoCD & Helm Chart
kubectl create namespace argocd
helm install argocd argo/argo-cd -n argocd
kubectl apply -f ../argocd/application.yaml
```

---

#### 6.2 GCP GKE Deployment

##### Step 1: Bootstrap GCP Remote State Storage
```bash
cd notemyshow-deployments/kubernetes/init-terraform-gcp
terraform init
terraform apply -auto-approve
```

##### Step 2: Provision GKE Cluster
```bash
cd ../terraform-gcp
terraform init
terraform apply -auto-approve
```

##### Step 3: Configure Credentials & Synchronize ArgoCD
```bash
# Fetch GKE Cluster Credentials
gcloud container clusters get-credentials notemyshow-gke --region us-central1-a

# Apply ArgoCD Application
kubectl apply -f ../argocd/application.yaml
```

---

# Part IV: System Component Architecture & Module Dependency Matrix

| System Component | Architectural Domain | Core Build Dependencies | Inter-Module Technical Relationships | Runtime Execution Lifecycle |
| :--- | :--- | :--- | :--- | :--- |
| **`notemyshow-frontend/shared`** | Multiplatform UI & Domain | Compose Multiplatform, Ktor Client, Coroutines | Consumed by `androidApp` (Gradle) and `iosApp` (Xcode Framework). | Compiles into KLIB for Android and Native Framework for iOS. |
| **`notemyshow-frontend/androidApp`**| Android Application Launcher | Jetpack Activity, Android SDK 37.2 | Wraps `shared` KMP module into Android Application package (`.apk`). | Launched by Android OS Application Process. |
| **`notemyshow-frontend/iosApp`** | iOS Application Launcher | SwiftUI, Xcode 15 Build Tools | Imports `shared.xcframework` produced by Kotlin Multiplatform. | Launched by iOS Application Main Loop. |
| **`gateway-service`** | Backend Edge Routing | Spring Cloud Gateway, Netty | Routes incoming API requests to downstream microservices on ports `8081-8088`. | Non-blocking Event Loop processing API requests. |
| **`auth-service`** | Authentication & Security | Spring Security, JWT, Spring Data JPA | Interacts with PostgreSQL `users` table; issues JWT tokens to Frontend. | Validates credentials and generates signed tokens. |
| **`user-service`** | Account Management | Spring Data JPA, Hibernate | Manages user profiles in PostgreSQL; invoked during user registration. | Synchronous REST service handling user profile queries. |
| **`movie-service`** | Movie Catalog | Spring Data JPA, Caffeine | Manages movie catalog in PostgreSQL with Caffeine L1 cache. | Read-optimized catalog service with in-memory caching. |
| **`theatre-service`** | Cinema & Screen Layouts | Spring Data JPA, Spring Data MongoDB | Stores theatre entity in PostgreSQL and screen grid templates in MongoDB. | Hybrid RDBMS/NoSQL service managing physical layouts. |
| **`show-service`** | Screening & Seat Locks | Spring Data JPA, MongoDB, Redis | Creates shows in Postgres, initializes MongoDB layout, executes Redis locks. | Manages real-time seat availability & concurrency. |
| **`booking-service`** | Transaction Orchestration | Spring Data JPA, Spring Web | SAGA Orchestrator coordinating `show-service` and `payment-service`. | Manages stateful ticket booking transactions. |
| **`payment-service`** | Payment Processing | Stripe Java SDK, Spring Data JPA | Interacts with Stripe API; receives Stripe Webhooks; updates Postgres. | Payment Intent processor and Webhook receiver. |
| **`notification-service`**| Communications Dispatch | Spring Email, Twilio SMS SDK | Consumes booking confirmation events; dispatches SMS and Email tickets. | Async message listener processing ticket deliveries. |
| **`terraform-aws` / `gcp`** | Infrastructure Provisioning | Terraform 1.17+, AWS 6.x / Google 8.x providers | Provisions VPCs, EKS/GKE clusters, node pools, and remote state backends. | Declarative state engine creating cloud resources. |
| **`helm` Chart** | Kubernetes Packaging | Helm 3.12+, Kubernetes Specs | Packages microservices, PostgreSQL, MongoDB, Redis into K8s manifests. | Deployed into Kubernetes via ArgoCD GitOps engine. |

---

# Part V: Local Developer Onboarding Guide

### 1. Prerequisites & Tooling Specifications

Ensure your local development environment has the following installed:

| Tool | Minimum Version | Technical Purpose & Required For |
| :--- | :--- | :--- |
| **JDK** | `17+` (OpenJDK / Corretto) | Gradle daemon, Spring Boot microservices compilation, Kotlin Multiplatform compiler. |
| **Android Studio** | `Hedgehog (2023.1.1+)` | Android SDK, Compose Multiplatform layout preview, Android Emulator. |
| **Xcode** | `15.0+` (macOS required) | iOS build toolchain, LLVM compiler, iOS Simulator, Swift/Objective-C interop. |
| **Docker & Compose**| `24.0+` | Container runtime, local PostgreSQL (`5432`), MongoDB (`27017`), Redis (`6379`). |
| **Terraform** | `1.5+` | Declarative Infrastructure as Code engine. |
| **Kubectl** | `1.28+` | Kubernetes cluster control plane CLI. |
| **Helm** | `3.12+` | Kubernetes application package manager. |
| **AWS CLI / gcloud**| Latest | Cloud provider authentication and cluster credential retrieval. |

---

### 2. Local Environment Execution Step-by-Step

#### Step 1: Clone Repository
```bash
git clone https://github.com/notemyshow/notemyshow.git
cd notemyshow
```

#### Step 2: Start Backend Infrastructure Containers
```bash
cd notemyshow-backend/docker-composes
docker-compose -f docker-compose-infra.yml up -d
```
*This starts local instances of PostgreSQL (`5432`), MongoDB (`27017`), and Redis (`6379`).*

#### Step 3: Run Backend Microservices
```bash
cd ..
./gradlew bootRun
```
*Verify that `gateway-service` is active at `http://localhost:8080`.*

#### Step 4: Run Frontend Application
- **Android**: Open `notemyshow-frontend` in Android Studio, select `androidApp` run configuration, and press **Run**.
- **iOS**: Open `notemyshow-frontend/iosApp/iosApp.xcodeproj` in Xcode, select an iOS Simulator (e.g. iPhone 15 Pro), and press **Cmd + R**.

---

# Part VI: Quality Assurance, Security & Best Practices

### 1. Automated Testing Strategy Specifications
- **Frontend Unit & State Tests**: Verifies MVI Reducer state transitions, StateFlow emissions, and Ktor `MockEngine` HTTP API mock responses.
- **Backend Service Tests**: JUnit 5 and Mockito tests for business logic, combined with `Testcontainers` for integration tests running against real PostgreSQL, MongoDB, and Redis containers.
- **Infrastructure Validation**: `terraform validate`, `tflint`, and `helm lint` executed automatically during CI/CD execution.

### 2. Security & Compliance Specifications
- **JWT Bearer Authentication**: Claims verified at `gateway-service` before proxying requests to downstream microservices.
- **PCI-DSS Compliance**: No raw credit card data passes through NoteMyShow servers. All card collection is delegated to the Stripe SDK, producing obfuscated PaymentIntent IDs.
- **Network Isolation**: GKE/EKS worker nodes run within private subnets without public IP addresses. Inter-service traffic is restricted via Kubernetes NetworkPolicies.
- **Least Privilege IAM**: Terraform roles operate under strictly defined AWS IAM policies and GCP Service Account permissions.

---

# License & Operations

Distributed under the **MIT License**. See `LICENSE` for details.

Developed with architectural excellence, combining modern **Compose Multiplatform** client UI, reactive **Spring Boot** microservices, and robust **Cloud Kubernetes** infrastructure.
