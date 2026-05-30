# Rate Limiter

A production-grade Rate Limiter built with Spring Boot and Redis.

## Algorithms Implemented
- Fixed Window Counter
- Token Bucket

## Tech Stack
- Java 21
- Spring Boot
- Redis
- Maven

## How to Run

### Prerequisites
- Java 21
- Redis running locally on port 6379

### Start Redis
brew services start redis

### Run the application
./mvnw spring-boot:run

## API Endpoints

### Fixed Window Rate Limiter
GET /api/test
Header: X-Client-Id: user123

### Token Bucket Rate Limiter
GET /api/test-bucket
Header: X-Client-Id: user123

## Responses
- 200 OK → Request allowed
- 429 Too Many Requests → Rate limit exceeded