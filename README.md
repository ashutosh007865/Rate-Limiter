# Rate Limiter

A production-grade Rate Limiter built with Spring Boot and Redis, implementing
two industry-standard algorithms with atomic operations to prevent race conditions.

---

## Problem It Solves

Without rate limiting, APIs are vulnerable to:
- Abuse and DDoS attacks
- Resource exhaustion from excessive requests
- Unfair usage by a single client affecting others

This project solves that by tracking and limiting requests per client
using Redis as a fast, distributed counter store.

---

## Algorithms Implemented

### 1. Fixed Window Counter
Divides time into fixed windows (e.g. 60 seconds) and counts requests
per client within each window. Simple and memory efficient.

**Limitation:** Vulnerable to boundary bursts — a client can make 2x
the allowed requests at the window boundary.

### 2. Token Bucket
Each client has a bucket of tokens that refills gradually over time.
Every request consumes one token. If the bucket is empty, the request
is rejected. Used by Stripe and AWS API Gateway.

**Advantage:** Smoother rate limiting with no boundary burst problem.

---

## Tech Stack

- Java 21
- Spring Boot 4.x
- Redis
- Lua Scripting (atomic operations)
- JUnit 5 + Mockito (unit testing)
- Maven

---

## Design Decisions

### Why Redis?
- In-memory storage means microsecond read/write latency
- Built-in TTL (time-to-live) automatically resets counters
- Supports atomic Lua scripts natively
- Scales across multiple application instances

### Why Lua Scripts?
Without Lua, rate limiting requires 3 separate Redis calls
(GET → check → SET/INCR). Between these calls, a race condition
can occur — two requests read the same count simultaneously and
both get allowed even when the limit is reached.

Lua scripts execute atomically inside Redis — the entire
read-check-write happens as one indivisible operation,
completely eliminating race conditions.

### Fail Closed Strategy
If Redis becomes unavailable, all requests are blocked rather
than allowed. This is intentional — a rate limiter that fails
open defeats its own purpose and leaves the system unprotected.

---

## How to Run

### Prerequisites
- Java 21
- Redis running locally on port 6379

### Start Redis
```bash
brew services start redis
```

### Run the application
```bash
./mvnw spring-boot:run
```

---

## API Endpoints

### Fixed Window Rate Limiter
```bash
curl -H "X-Client-Id: user123" http://localhost:8080/api/test
```

### Token Bucket Rate Limiter
```bash
curl -H "X-Client-Id: user123" http://localhost:8080/api/test-bucket
```

### Responses

| Status | Meaning |
|--------|---------|
| 200 OK | Request allowed |
| 429 Too Many Requests | Rate limit exceeded |

---

## Rate Limit Configuration

| Parameter | Value |
|-----------|-------|
| Max Requests (Fixed Window) | 5 per 60 seconds |
| Max Tokens (Token Bucket) | 5 tokens |
| Refill Rate (Token Bucket) | 5 tokens per 60 seconds |

---

## Running Tests

```bash
./mvnw test
```

Test coverage includes:
- Allow request when under limit
- Block request when limit exceeded
- Fail closed when Redis is unavailable

---

## Known Limitations

- Token counts stored as floating point — minor precision
  loss possible over very long periods
- No per-route or per-method rate limiting yet
- No dashboard or metrics endpoint currently