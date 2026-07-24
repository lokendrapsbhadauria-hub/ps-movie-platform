# PS Movie Platform

Online Movie Ticket Booking Platform for B2B (Theatre Partners) and B2C (End Customers).

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot 3.2 |
| Frontend | React 19, Vite 8, React Router 7 |
| Database | PostgreSQL 15 |
| Cache | Redis 7 |
| Queue | RabbitMQ 3.13 |
| Security | JWT + Spring Security |
| Container | Docker + Docker Compose |

## Quick Start (Docker)

```bash
git clone <repo-url> ps-movie-platform
cd ps-movie-platform
docker compose -f docker/docker-compose.yml up -d --build
```

Wait ~20 seconds for the backend to start, then:

| Service | URL |
|---------|-----|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| RabbitMQ Console | http://localhost:15672 (ps_rabbit / ps_rabbit_password) |

## Seed Data

On every backend restart (`ddl-auto: create`), the database is recreated and seeded with:

| Entity | Count | Details |
|--------|-------|---------|
| Cities | 3 | Delhi, Mumbai, Bangalore |
| Users | 2 | admin@psmovies.com / admin123, partner@psmovies.com / partner123 |
| Theatres | 3 | PVR Select Citywalk, INOX Nehru Place, PVR Phoenix Mall |
| Screens | 6 | IMAX, Standard, Dolby, Premium variants |
| Seat Layouts | ~720 | 12 rows x 10 seats per screen, tiered pricing |
| Movies | 6 | Pushpa 2, Singham Again, Bhool Bhulaiyaa 3, 12th Fail, Dune: Part Two, Stree 2 |
| Shows | 18 | Spread across today and next 2 days |

> **Note:** Since the DB is recreated on each restart, you must register/login again after every restart. The frontend clears stale auth automatically on 401/403.

## User Flow

1. Register or login at `/login`
2. Browse movies on the home page `/`
3. Click a movie to see details and showtimes `/movies/:id`
4. Pick a date, then click "Book" on a showtime
5. Select seats on the seat map (max 10)
6. Confirm booking (mock payment)
7. View bookings at `/bookings`

## Project Structure

```
ps-movie-platform/
├── backend/                          # Spring Boot application
│   ├── pom.xml
│   └── src/main/java/com/ps/movie/
│       ├── PsMoviePlatformApplication.java
│       ├── config/                   # Security, JWT, Redis, RabbitMQ config
│       ├── controller/               # 8 REST controllers (31 endpoints)
│       ├── dto/                      # Request/Response DTOs
│       ├── entity/                   # 11 JPA entities
│       ├── exception/                # Global exception handler
│       ├── middleware/                # JWT authentication filter
│       ├── repository/               # Spring Data JPA repositories
│       ├── scheduler/                # Booking expiry scheduler
│       └── service/                  # Business logic + AI recommendations
├── frontend/                         # React + Vite application
│   ├── src/
│   │   ├── api.js                    # API client with JWT handling
│   │   ├── App.jsx                   # Route definitions
│   │   ├── context/AuthContext.jsx   # Auth state management
│   │   ├── components/Navbar.jsx     # Navigation bar
│   │   └── pages/                    # 6 pages (Home, MovieDetail, SeatSelection, Login, Register, Bookings)
│   ├── nginx.conf                    # Proxies /api/ to backend
│   └── Dockerfile                    # Multi-stage: node build + nginx serve
├── docker/
│   ├── docker-compose.yml            # 5 services: app, postgres, redis, frontend, rabbitmq
│   ├── Dockerfile                    # Multi-stage: maven build + JRE 21
│   └── init.sql                      # PostgreSQL schema
└── docs/
    └── ARCHITECTURE.md               # Detailed architecture documentation
```

## API Overview

### Public (no auth)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/register` | Register new user |
| POST | `/auth/login` | Login |
| GET | `/movies/active` | All active movies |
| GET | `/movies/{id}` | Movie details |
| GET | `/shows/movie/{movieId}/city/{cityId}/date/{date}` | Shows by movie, city, date |
| GET | `/shows/{id}` | Show details with seat map |

### Authenticated (JWT required)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/bookings` | Create booking |
| PUT | `/bookings/{id}/confirm?paymentId=` | Confirm booking |
| PUT | `/bookings/{id}/cancel` | Cancel booking |
| GET | `/bookings/user` | User's bookings |

### Partner only
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/theatres/partner/{partnerId}` | Create theatre |
| POST | `/screens/theatre/{theatreId}` | Create screen |
| POST | `/shows` | Create show |

Full API documentation: http://localhost:8080/swagger-ui.html

## Booking Lifecycle

```
User selects seats → POST /bookings (PENDING, 10-min expiry)
    → PUT /bookings/{id}/confirm (CONFIRMED)
    → or PUT /bookings/{id}/cancel (CANCELLED)
    → or auto-expired by scheduler (CANCELLED)
```

Pricing: `finalAmount = (basePrice x seatMultiplier x seatCount) + 2.5% convenience fee`

Seat multipliers: REGULAR = 1.0x, PREMIUM = 1.5x, RECLINER = 2.0x, VIP = 1.5x

## Architecture Highlights

- **JWT auth**: Tokens contain userId + email + role. Filter extracts email, loads UserDetails, sets userId as principal.
- **Security paths**: Context-path `/api/v1` is stripped before Spring Security matching. Browsing endpoints are public; bookings require auth.
- **RabbitMQ**: Booking CONFIRMED events trigger async AI preference updates via message queues.
- **AI Recommendations**: Content-based scoring (genre match + language match + rating + recency). Cached in Redis with 24h TTL.
- **Soft deletes**: Movies, screens, theatres, shows use `isActive = false` instead of row deletion.

## Common Issues

| Problem | Solution |
|---------|----------|
| "No shows available" | Check city ID matches seeded data (`c0000000-...` not `00000000-...`) |
| "User not authenticated" | Re-login after backend restart (DB is recreated) |
| 403 on booking | Stale token from deleted user; frontend auto-clears on next request |
| Poster images broken | Seed data uses empty URLs; frontend shows letter placeholders |

## License

MIT License
