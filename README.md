# SkyGate

[![CI](https://github.com/JakubKrzak/skygate/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/JakubKrzak/skygate/actions/workflows/ci.yml)

SkyGate is a REST API for managing and verifying boarding passes, modelled on how
passengers are processed at an airport. It is planned as two services:

- **DCS** (Departure Control System) holds flights, bookings, passengers and
  boarding passes. It decides who is allowed to fly. In progress.
- **Gate** scans boarding passes and decides whether a passenger may board. Planned.

## What works today

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/flights` | Create a flight |
| `GET` | `/api/v1/flights/{publicId}` | Get a flight |
| `GET` | `/api/v1/flights?flightNumber=` | Search flights (paginated) |
| `POST` | `/api/v1/persons` | Register a person with a travel document |
| `GET` | `/api/v1/persons/{publicId}` | Get a person |
| `GET` | `/api/v1/booking/{publicId}` | Get a booking |
| `GET` | `/api/v1/booking/by-reference/{bookingReference}` | Get a booking by reference |
| `POST` | `/api/v1/passengers` | Add a passenger to a flight |

When a passenger is added:

- the flight must be scheduled and the booking confirmed,
- the passenger type must match the age: adult (12+), child (2-11), infant (0-1),
- an infant must travel with another passenger on the same flight,
- a person can be on a flight only once, and ticket numbers are unique.

The API has no authentication yet, so it should not be exposed publicly.

## Design notes

- Document numbers are encrypted with AES-256-GCM. A separate HMAC-SHA256 blind
  index detects duplicates without decrypting.
- The API uses public UUIDs, never internal database IDs.
- Errors are returned as `ProblemDetail` (RFC 9457) from a central handler.
- The schema is managed by Flyway. Hibernate only validates it.
- Repository tests run against real PostgreSQL using Testcontainers.
- Every pull request to `main` has to pass the build and tests in GitHub Actions.

## Tech stack

Java 21, Spring Boot 4.1, Spring Data JPA, PostgreSQL, Flyway, MapStruct, Lombok,
Maven, Docker Compose, JUnit, Mockito, AssertJ, Testcontainers.

## Running locally

You need JDK 21 and Docker.

1. Copy the example configuration:

   ```bash
   cp .env.example .env
   ```

2. Fill in the values. The current key version is `000`. Generate each of the two
   keys separately:

   ```bash
   openssl rand -base64 32
   ```

3. Load the variables and start the application. Docker Compose starts the
   database automatically.

   ```bash
   set -a; source .env; set +a
   ./mvnw spring-boot:run
   ```

## Tests

```bash
./mvnw verify
```

Only Docker has to be running. The tests use their own database and dummy keys.

## Planned

- Passenger lookup
- Creating bookings through the API
- Check-in and boarding pass issuing
- Controller tests
- Authentication and roles (admin, flight operator, passenger)
- Gate service: scan the barcode, check the flight, look up the boarding pass,
  accept or reject the passenger
