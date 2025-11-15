# Movie Info Service

Small Spring Boot REST API that calls OMDb or TMDB (choose via `GET /movies/{title}?api=OMDB|TMDB`), normalizes the response into a lightweight JSON list, caches successful searches in Redis, and records the normalized title/API pair in MySQL for analytics.

## Requirements
- JDK 25+, Maven Wrapper (`./mvnw`)
- Running MySQL 8.x and Redis 7.x instances
- OMDb and TMDB credentials exported as `OMDB_API_KEY` and `TMDB_API_KEY`

## Getting Started
1. Export database/Redis URLs and API keys (see `src/main/resources/application.yaml` for defaults).
2. Start dependencies, e.g. `docker-compose up`.
3. Run the service:
   ```bash
   ./mvnw clean package
   ./mvnw spring-boot:run
   ```
4. Query it:
   ```bash
   curl "http://localhost:8080/movies/Inception?api=OMDB"
   ```
