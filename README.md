# Krikbuzz Live — Real-Time Cricket Platform with AI

A full-stack, real-time cricket match centre featuring live WebSocket ball-by-ball streaming with sequence replay, over score predictions, a live fan leaderboard, AI-moderated rate-limited fan chat, asynchronous AI commentary, a grounded **Ask the Match** AI assistant, JWT RBAC security (`FAN` / `ADMIN`), and an Admin Operations Dashboard.

## Architecture Overview

```text
cricket/
├── backend/                     # Java 21 + Spring Boot 3.3 + PostgreSQL + WebSocket
│   └── src/main/java/com/krikbuzz/live/
│       ├── admin/               # Admin overview, simulation controls, health check
│       ├── ai/                  # Gemini/Groq/Grounded-Fallback providers, async commentary, moderation, Ask the Match
│       ├── auth/                # JWT authentication, signup/login, Spring Security filter
│       ├── ball/                # BallEvent entity, seq-based replay repository & REST fallback
│       ├── chat/                # Match chat rooms, 5 msg/10s sliding-window rate limiter, AI moderation
│       ├── config/              # SecurityConfig, WebSocketConfig, AsyncConfig, AppProperties, DataSeeder
│       ├── exception/           # Typed exceptions & GlobalExceptionHandler (422, 429, 409, 403, 401)
│       ├── leaderboard/         # Persistent fan rankings & podium API
│       ├── match/               # Match, BattingStat, BowlingStat entities, scorecards & over summaries
│       ├── prediction/          # Over-based predictions, locking, exact/adjacent scoring (10/3/0)
│       ├── simulator/           # Continuous demo ball generator (3s interval), cricket scoring engine
│       ├── user/                # User entity & Role (FAN / ADMIN)
│       └── websocket/           # Raw WebSocket handler `/ws?matchId={id}&since={seq}` + replay buffer
├── frontend/                    # React 18 + Vite + Bootstrap 5 + Axios + Native WebSocket
│   └── src/
│       ├── api/                 # Centralized Axios client & feature API services
│       ├── components/          # common, matches, scoreboard, overview, commentary, scorecard, predictions, leaderboard, chat, ai
│       ├── constants/           # Environment config & prediction buckets
│       ├── context/             # AuthContext & ToastContext
│       ├── hooks/               # useMatchLive (REST hydrate + WS replay + live fan-out)
│       ├── pages/               # Home, MatchCentre, Predictions, Leaderboard, Login, Signup, AdminDashboard, NotFound
│       ├── routes/              # AppRoutes, ProtectedRoute, AdminRoute
│       ├── styles/              # Krikbuzz Live design system (Navy #101B35, Green #00A86B, Lime #B6F23A)
│       ├── utils/               # formatters, cricket helpers, auth storage
│       └── websocket/           # Dedicated MatchWebSocketClient with auto-reconnect & seq dedup
└── docker-compose.yml           # PostgreSQL 16 database service
```

## Quick Start

### 1. Start PostgreSQL

Using Docker Compose:
```bash
docker compose up -d postgres
```
Or point `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` to any running PostgreSQL 15/16 instance with a database named `krikbuzz`.

### 2. Run the Spring Boot Backend

```bash
cd backend
mvn spring-boot:run
```
*(Or copy `.env.example` environment variables as desired — defaults connect to `jdbc:postgresql://localhost:5432/krikbuzz` with `postgres`/`postgres` and auto-start the `demo` match simulator every 3 seconds.)*

Optional AI configuration:
- **Gemini**: Set `AI_PROVIDER=gemini` and `GEMINI_API_KEY=<your-key>`
- **Groq**: Set `AI_PROVIDER=groq` and `GROQ_API_KEY=<your-key>`
- **Grounded Local Fallback (default when no API key is set)**: Automatically generates deterministic commentary, enforces strict abuse/spam moderation (HTTP `422`), and answers **Ask the Match** strictly from live PostgreSQL match records without inventing statistics.

### 3. Run the React Frontend

```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173 in your browser. Vite proxies `/api` and `/ws` directly to `http://localhost:8080`.

## Demo Accounts

| Role  | Email                     | Password    |
|-------|---------------------------|-------------|
| ADMIN | `admin@krikbuzz.live`     | `Admin@123` |
| FAN   | `viratfan@krikbuzz.live`  | `Fan@123`   |

## Real-Time WebSocket Protocol

Connect using the **native WebSocket API**:
```text
ws://localhost:8080/ws?matchId=demo&since=0
```
Optional query parameter: `&token=<jwt>` (identifies user in Admin connected-clients monitoring).

On connect / reconnect:
1. Server sends `CONNECTED` with current match metadata.
2. Server replays every missed `BALL` event from PostgreSQL with `seq > since` in strict ascending order, buffering concurrent live events.
3. Server sends `REPLAY_COMPLETE` (`{ replayedCount, lastSeq }`), flushes buffered live balls deduplicated by `seq`, then streams live updates seamlessly:
   - `BALL` — immediate ball delivery & scoreboard update (never delayed by AI!)
   - `BALL_COMMENTARY` — async AI commentary enrichment for a delivered `seq`
   - `CHAT_MESSAGE` — live match chat room broadcast
   - `PREDICTION_LOCKED` / `PREDICTION_SETTLED` — prediction lifecycle events
   - `LEADERBOARD_UPDATE` — real-time rankings broadcast after over settlement
   - `MATCH_STATUS` — simulation start/stop/reset updates

REST fallback for missed balls:
```text
GET /api/matches/{matchId}/balls?since={seq}&limit={limit}
```

## REST API Summary

- **Auth**: `POST /api/auth/signup`, `POST /api/auth/login`, `GET /api/auth/me`
- **Matches & Balls**: `GET /api/matches`, `GET /api/matches/{matchId}`, `GET /api/matches/{matchId}/scorecard`, `GET /api/matches/{matchId}/overs`, `GET /api/matches/{matchId}/balls?since={seq}`
- **Predictions**: `GET /api/matches/{matchId}/predictions/upcoming`, `POST /api/matches/{matchId}/predictions`, `GET /api/predictions/me`
  - Buckets: `ZERO_TO_FIVE` (0–5), `SIX_TO_TEN` (6–10), `ELEVEN_PLUS` (11+)
  - Scoring: **10 pts** exact, **3 pts** adjacent, **0 pts** opposite
  - Locks immediately when the first ball of the target over is bowled (`409 Conflict` if locked)
- **Leaderboard**: `GET /api/leaderboard?limit=50`
- **Fan Chat**: `GET /api/matches/{matchId}/chat`, `POST /api/matches/{matchId}/chat`
  - Rate limit: **5 messages / 10 seconds** per user (`HTTP 429` with `Retry-After`)
  - AI Moderation: abusive/hate/spam messages return **`HTTP 422 Unprocessable Entity`**
- **Ask the Match (AI)**: `POST /api/matches/{matchId}/ai/ask` (grounded strictly in live PostgreSQL match stats)
- **Admin (ADMIN role only)**:
  - `GET /api/admin/overview`
  - `POST /api/admin/matches/{matchId}/simulate/start`
  - `POST /api/admin/matches/{matchId}/simulate/stop`
  - `POST /api/admin/matches/{matchId}/simulate/step`
  - `POST /api/admin/matches/{matchId}/simulate/reset`
  - `GET /api/admin/connections`

## Running Tests

**Backend tests** (JUnit 5 + Spring Boot MockMvc integration tests):
```bash
cd backend
mvn test
```

**Frontend tests** (Vitest + React Testing Library) & production build:
```bash
cd frontend
npm test
npm run build
```

> **Note on Databases**: PostgreSQL is strictly used at runtime (`application.yml`). H2 in PostgreSQL-compatibility mode is configured **only** in Maven `test` scope (`application-test.yml`) so unit/integration tests run reliably in CI without requiring an external PostgreSQL daemon.
