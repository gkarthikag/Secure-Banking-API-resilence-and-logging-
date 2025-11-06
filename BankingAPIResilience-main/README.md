# Banking API - Secure + Resilience + Logging (Spring Boot)

This project implements a simple Banking REST API with:
- JWT authentication (custom OncePerRequestFilter)
- Structured logging (SLF4J + Logback)
- Resilience4j RateLimiter (per-user) applied to withdrawals
- MySQL (JPA) for persistence
- Endpoints:
  - POST /api/auth/register  {username, password}
  - POST /api/auth/login     {username, password} -> returns JWT
  - GET  /api/account/balance (Auth required)
  - POST /api/account/deposit  {amount}
  - POST /api/account/withdraw {amount} (rate-limited to 3 requests per 10s per user)

## Run
1. Configure `src/main/resources/application.properties` with your MySQL credentials and DB.
2. Build: `mvn clean package`
3. Run:  `java -jar target/banking-api-0.0.1-SNAPSHOT.jar`

## Notes
- For demo purposes secrets are in source. Move them to env in production.
- Passwords are stored as bcrypt hashes.
- RateLimiter registry creates a per-user limiter named `withdraw-{username}` with 3 calls per 10 seconds.
