# Earthquake Web App

Production-oriented Spring Boot application for fetching, filtering, storing, and exposing earthquake data from the USGS GeoJSON feed.

## Tech Stack

- Java 21
- Spring Boot
- Spring Web + WebClient
- Spring Data JPA
- Flyway
- PostgreSQL
- Lombok
- H2 + MockWebServer for integration testing

## Features

- Fetches earthquake data from the USGS all-hour GeoJSON feed
- Parses GeoJSON and extracts magnitude, mag type, place, title, event time, latitude, and longitude
- Filters records by minimum magnitude and configurable timestamp
- Replaces all stored data before persisting the newest filtered dataset
- Exposes REST endpoints using DTOs instead of JPA entities
- Centralized exception handling for API, JSON, and database failures

## Project Structure

- `controller`: REST endpoints
- `service`: business logic and orchestration
- `repository`: JPA access layer
- `dto`: API response models
- `entity`: persistence models
- `client`: external USGS API client
- `mapper`: entity to DTO conversion
- `exception`: centralized error handling
- `config`: typed application configuration and beans
- `db/migration`: Flyway versioned database migrations

## Configuration

Update `src/main/resources/application.yml` with your PostgreSQL settings:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/earthquake
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: validate
```

Application-specific settings:

```yaml
earthquake:
  feed-url: https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_hour.geojson
  minimum-magnitude: 2.0
  fetch-after-timestamp: 2024-01-01T00:00:00Z
```

## Run

1. Start PostgreSQL and create the `earthquake` database.
2. Run `./mvnw spring-boot:run` on macOS/Linux or `mvnw.cmd spring-boot:run` on Windows.
3. The application starts on `http://localhost:8080`.

## REST API

- `GET /api/earthquakes` returns all stored earthquakes
- `POST /api/earthquakes/fetch` fetches, filters, clears old data, and stores new records
- `DELETE /api/earthquakes/{id}` deletes a record by id

## Swagger / OpenAPI

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Testing

Run tests with:

- `./mvnw test`
- `mvnw.cmd test`

The integration test uses H2 and a mocked USGS HTTP server, so PostgreSQL is not required for test execution.
Flyway is enabled for runtime profiles and disabled in the test profile.
