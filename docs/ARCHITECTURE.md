# PS Movie Platform - Architecture Documentation

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      BROWSER (port 3000)                     │
│                  React 19 + Vite 8 SPA                       │
│         Navbar → Home → MovieDetail → SeatSelection          │
│                  Login / Register / Bookings                  │
└─────────────────────────┬───────────────────────────────────┘
                          │ /api/* proxied via nginx
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                  SPRING BOOT (port 8080)                      │
│              context-path: /api/v1                             │
│                                                               │
│  ┌─────────────────────────────────────────────────────────┐ │
│  │                  Security Filter Chain                    │ │
│  │  JwtAuthenticationFilter → AuthorizationFilter           │ │
│  │  (extracts JWT, loads userId, sets SecurityContext)      │ │
│  └─────────────────────────────────────────────────────────┘ │
│                                                               │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐        │
│  │   Auth   │ │  Movie   │ │  Show    │ │ Booking  │        │
│  │Controller│ │Controller│ │Controller│ │Controller│        │
│  └────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘        │
│       │             │            │             │               │
│  ┌────▼─────┐ ┌────▼─────┐ ┌───▼──────┐ ┌───▼──────┐        │
│  │  Auth    │ │  Movie   │ │  Show    │ │ Booking  │        │
│  │ Service  │ │ Service  │ │ Service  │ │ Service  │        │
│  └────┬─────┘ └────┬─────┘ └───┬──────┘ └───┬──────┘        │
│       │             │           │             │               │
│  ┌────▼─────────────▼───────────▼─────────────▼──────┐       │
│  │              Spring Data JPA Repositories           │       │
│  └─────────────────────┬─────────────────────────────┘       │
│                        │                                      │
│  ┌─────────────────────┼─────────────────────┐               │
│  │  MessageProducer    │   AIRecommendation  │               │
│  │  (RabbitMQ)         │   Service (Redis)   │               │
│  └─────────────────────┼─────────────────────┘               │
└────────────────────────┼─────────────────────────────────────┘
                         │
         ┌───────────────┼───────────────┐
         ▼               ▼               ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│  PostgreSQL  │ │    Redis     │ │   RabbitMQ   │
│   (5433)     │ │   (6379)     │ │ (5672/15672) │
│              │ │  Cache +     │ │  3 Queues:   │
│  11 tables   │ │  Preferences │ │  booking,    │
│  10 indexes  │ │  24h TTL     │ │  notification│
└──────────────┘ └──────────────┘ │  payment     │
                                  └──────────────┘
```

## Entity Relationship Diagram

```
┌──────────────┐       ┌──────────────────┐       ┌──────────────┐
│    users     │       │ theatre_partners │       │    cities    │
├──────────────┤       ├──────────────────┤       ├──────────────┤
│ id (PK)      │       │ id (PK)          │       │ id (PK)      │
│ email (UQ)   │       │ company_name     │       │ name         │
│ phone (UQ)   │       │ contact_person   │       │ state        │
│ password_hash│       │ email (UQ)       │       │ country      │
│ first_name   │       │ phone            │       │ is_active    │
│ last_name    │       │ password_hash    │       └──────┬───────┘
│ city         │       │ commission_rate  │              │
│ is_verified  │       │ is_verified      │              │
│ is_active    │       │ is_active        │              │
└──────┬───────┘       └────────┬─────────┘              │
       │                        │                        │
       │                        ▼                        │
       │               ┌──────────────────┐              │
       │               │    theatres      │◄─────────────┘
       │               ├──────────────────┤
       │               │ id (PK)          │
       │               │ partner_id (FK)  │
       │               │ city_id (FK)     │
       │               │ name, address    │
       │               │ total_screens    │
       │               └────────┬─────────┘
       │                        │
       │                        ▼
       │               ┌──────────────────┐
       │               │     screens      │
       │               ├──────────────────┤
       │               │ id (PK)          │
       │               │ theatre_id (FK)  │
       │               │ name             │
       │               │ screen_type      │  STANDARD|IMAX|DOLBY|PREMIUM
       │               │ has_dolby_atmos  │
       │               │ has_imax, has_3d │
       │               └────────┬─────────┘
       │                        │
       │                        ▼
       │               ┌──────────────────┐
       │               │  seat_layouts    │
       │               ├──────────────────┤
       │               │ id (PK)          │
       │               │ screen_id (FK)   │
       │               │ row_label        │  A, B, C...
       │               │ seat_number      │
       │               │ seat_type        │  REGULAR|PREMIUM|RECLINER|VIP
       │               │ price_multiplier │  1.0x | 1.5x | 2.0x | 1.5x
       │               └──────────────────┘
       │
       │  ┌──────────────────┐       ┌──────────────────┐
       │  │     movies       │       │  movie_languages │
       │  ├──────────────────┤       ├──────────────────┤
       │  │ id (PK)          │       │ movie_id (FK)    │
       │  │ title            │       │ language         │
       │  │ description      │       └──────────────────┘
       │  │ duration_minutes │
       │  │ genre            │       ┌──────────────────┐
       │  │ release_date     │       │   movie_cast     │
       │  │ director         │       ├──────────────────┤
       │  │ poster_url       │       │ movie_id (FK)    │
       │  │ rating           │       │ cast_member      │
       │  └────────┬─────────┘       └──────────────────┘
       │           │
       │           ▼
       │  ┌──────────────────┐
       │  │      shows       │
       │  ├──────────────────┤
       │  │ id (PK)          │
       │  │ movie_id (FK)    │
       │  │ screen_id (FK)   │
       │  │ show_date        │
       │  │ show_time        │
       │  │ language         │
       │  │ base_price       │
       │  │ is_active        │
       │  └────────┬─────────┘
       │           │
       ▼           ▼
┌──────────────────────────┐
│       bookings           │
├──────────────────────────┤
│ id (PK)                  │
│ user_id (FK)             │
│ show_id (FK)             │
│ booking_reference (UQ)   │  "PS" + timestamp
│ total_amount             │
│ convenience_fee          │  2.5%
│ final_amount             │
│ status                   │  PENDING|CONFIRMED|CANCELLED|REFUNDED|FAILED
│ payment_id               │
│ expires_at               │  bookedAt + 10 min
└────────────┬─────────────┘
             │
             ▼
┌──────────────────────────┐
│      booked_seats        │
├──────────────────────────┤
│ id (PK)                  │
│ booking_id (FK)          │
│ seat_id (FK)             │
│ price                    │  basePrice x priceMultiplier
│ status                   │  RESERVED|CONFIRMED|CANCELLED
└──────────────────────────┘
```

## Security Configuration

### Request Authorization Rules

Context-path `/api/v1` is stripped before Spring Security matches paths:

| Path Pattern | Access | Notes |
|---|---|---|
| `/auth/**` | Public | Login, register |
| `/movies/**` | Public | Browse movies |
| `/shows/**` | Public | Browse shows |
| `/screens/**` | Public | View screens |
| `/theatres/**` | Public | View theatres |
| `/recommendations/**` | Public | AI recommendations |
| `POST /bookings/**` | Authenticated | Create booking |
| `PUT /bookings/**` | Authenticated | Confirm/cancel booking |
| `GET /bookings/**` | Authenticated | View bookings |
| `/admin/**` | ROLE_ADMIN | Admin operations |
| `/partner/**` | ROLE_PARTNER | Partner operations |

### JWT Flow

```
1. Client sends POST /auth/login with {email, password}
2. AuthService validates credentials, generates JWT:
   - Subject: userId (UUID)
   - Claims: email, role (ROLE_USER or ROLE_PARTNER)
   - Expiry: 24 hours
3. Client stores token in localStorage
4. On each request, api.js adds Authorization: Bearer <token>
5. JwtAuthenticationFilter:
   a. Extracts token from header
   b. Validates signature + expiry
   c. Extracts email from token
   d. Loads UserDetails from DB (user or theatre_partner)
   e. Sets Authentication with userId as principal
6. Controller accesses userId via authentication.getName()
```

## Services

### Docker Compose

| Service | Image | Port | Purpose |
|---------|-------|------|---------|
| app | Custom (Maven + JRE 21) | 8080 | Spring Boot backend |
| postgres | postgres:15-alpine | 5433 | Primary database |
| redis | redis:7-alpine | 6379 | AI recommendation cache |
| frontend | Custom (Node + nginx) | 3000 | React SPA |
| rabbitmq | rabbitmq:3.13-management | 5672, 15672 | Async messaging |

### RabbitMQ Queues

| Queue | Producer | Consumer | Purpose |
|-------|----------|----------|---------|
| booking.queue | MessageProducer | MessageConsumer | Triggers AI preference update on CONFIRMED |
| notification.queue | MessageProducer | MessageConsumer | Logs notification events |
| payment.queue | MessageProducer | MessageConsumer | Logs payment events |

### AI Recommendation Service

- **Algorithm**: Content-based scoring
- **Score** = genre preference match + language preference match + (rating x 0.5) + recency bonus
- **Input**: User booking history (genre/language patterns)
- **Output**: Top 20 movies sorted by score
- **Cache**: Redis with 24h TTL, key prefix `recommendations:`
- **Trigger**: Booking CONFIRMED events via RabbitMQ update user preferences asynchronously

## Booking Flow

```
User selects seats
        │
        ▼
POST /api/v1/bookings
  - Validate user exists
  - Validate show exists
  - Validate seat count <= 10
  - Validate all seat IDs exist in DB
  - Check seats not already booked (RESERVED or CONFIRMED)
  - Calculate: total = sum(basePrice x priceMultiplier) for each seat
  - Calculate: convenienceFee = total x 2.5%
  - Calculate: finalAmount = total + convenienceFee
  - Generate reference: "PS" + System.currentTimeMillis() % 1000000
  - Create Booking (PENDING, expiresAt = now + 10 min)
  - Create BookedSeats (RESERVED status)
        │
        ▼
PUT /api/v1/bookings/{id}/confirm?paymentId=xxx
  - Validate booking is PENDING
  - Validate not expired
  - Set status = CONFIRMED
  - Set all BookedSeats = CONFIRMED
  - Publish booking.confirmed event to RabbitMQ
        │
        ▼
MessageConsumer receives event
  - Calls AIRecommendationService.updateUserPreferences()
  - Analyzes genre/language patterns from booking history
  - Updates Redis cache
```

### Scheduled Tasks

- `BookingScheduler`: Runs periodically, finds PENDING bookings past `expiresAt`, sets them to CANCELLED

## Key Enums

| Enum | Values | Used In |
|------|--------|---------|
| ScreenType | STANDARD, IMAX, DOLBY, PREMIUM | screens.screen_type |
| SeatType | REGULAR, PREMIUM, RECLINER, VIP | seat_layouts.seat_type |
| BookingStatus | PENDING, CONFIRMED, CANCELLED, REFUNDED, FAILED | bookings.status |
| BookedSeatStatus | RESERVED, CONFIRMED, CANCELLED | booked_seats.status |
| PaymentMethod | CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, WALLET | bookings (via request) |
| PaymentStatus | PENDING, SUCCESS, FAILED, REFUNDED | payments.status |

## Key Design Decisions

1. **`ddl-auto: create`**: Schema is recreated on every restart. Seed data via `data.sql` is inserted on each boot using `spring.jpa.defer-datasource-initialization: true`. This means users must re-register after restarts.

2. **ElementCollection tables**: `movie_languages` and `movie_cast` are separate tables (not columns in `movies`), because Hibernate 6 stores `@ElementCollection` in collection tables.

3. **Hibernate naming**: `CamelCaseToUnderscoresNamingStrategy` converts camelCase to snake_case. Fields like `has3d` stay as `has3d` (no extra underscore).

4. **Soft deletes**: All major entities use `isActive = false` instead of SQL DELETE, preserving referential integrity.

5. **Seat pricing**: Base price is set on the Show entity; each seat type applies a multiplier (REGULAR=1.0x, PREMIUM=1.5x, RECLINER=2.0x, VIP=1.5x).

---

*Document Version: 2.0 - July 2026*
