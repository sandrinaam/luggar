# Luggar

Luggar is a REST API for booking luggage storage. Owners list storage locations, clients reserve space for their bags
for a period of time, and a QR code is used at drop-off and pick-up.

Built as a project for the **SAP Mentorship Program**.

## Features

- **JWT authentication** with three roles: `CLIENT`, `OWNER`, `ADMIN`
- **Availability check with a sweep line algorithm** — a reservation is accepted only if the location has enough free
  space for the whole requested period
- **Pricing** — base price of the location × luggage type coefficients × number of days, plus a fixed service fee
- **QR code** for every reservation, generated as a PNG image (ZXing)
- **Ownership checks** — users can only see and change their own reservations, profiles and locations
- **Centralized validation** in `UserValidator` and `ReservationValidator`
- **Database migrations** with Liquibase

## Tech stack

|                |                                                           |
|----------------|-----------------------------------------------------------|
| Language       | Java 25                                                   |
| Framework      | Spring Boot 4.1 (Web MVC, Data JPA, Validation, Security) |
| Database       | MySQL 8                                                   |
| Migrations     | Liquibase                                                 |
| Authentication | JWT (jjwt), BCrypt password hashing                       |
| QR codes       | ZXing                                                     |
| Build          | Maven (Maven Wrapper included)                            |
| API testing    | Postman                                                   |

## Getting started

### Prerequisites

- Java 25
- MySQL 8 running on `localhost:3306`

The database `luggar` is created automatically on first start, and Liquibase creates all tables.

### Configuration

Create `src/main/resources/secret.properties` (it is in `.gitignore` and must never be committed):

```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
jwt.secret=YOUR_BASE64_SECRET
jwt.expiration-ms=3600000
```

Generate `jwt.secret` with:

```bash
openssl rand -base64 32
```

The key must be at least 32 bytes. `jwt.expiration-ms` is the token lifetime (3600000 ms = 1 hour).

Other settings are in `application.properties`, for example the service fee:

```properties
luggar.service-fee=1.50
```

### Run

```bash
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd spring-boot:run`. The API runs on `http://localhost:8080/api`.

### Creating an admin

Registration as `ADMIN` is not allowed. Register a normal user and promote it in MySQL:

```sql
UPDATE users
SET role = 'ADMIN'
WHERE email = 'admin@example.com';
```

Log in again afterwards — the role is stored in the token.

## Authentication

1. Register with `POST /api/user`
2. Log in with `POST /api/auth/login` — the response contains a token
3. Send the token in every other request:

```
Authorization: Bearer <token>
```

A missing or invalid token returns **401**. A valid token without the required role or ownership returns **403**.

## API

### Auth

| Method | Endpoint          | Access | Description           |
|--------|-------------------|--------|-----------------------|
| POST   | `/api/auth/login` | public | Log in, returns a JWT |

### Users

| Method | Endpoint         | Access    | Description                                                      |
|--------|------------------|-----------|------------------------------------------------------------------|
| POST   | `/api/user`      | public    | Register (`CLIENT` or `OWNER`)                                   |
| GET    | `/api/user/me`   | logged in | My profile                                                       |
| PUT    | `/api/user/me`   | logged in | Update my profile (role cannot be changed, password is optional) |
| DELETE | `/api/user/me`   | logged in | Delete my account (only without reservations or locations)       |
| GET    | `/api/user`      | ADMIN     | All users                                                        |
| GET    | `/api/user/{id}` | ADMIN     | User by id                                                       |
| DELETE | `/api/user/{id}` | ADMIN     | Delete a user                                                    |

### Storage locations

| Method | Endpoint             | Access                | Description                                                      |
|--------|----------------------|-----------------------|------------------------------------------------------------------|
| GET    | `/api/location`      | public                | All locations                                                    |
| GET    | `/api/location/{id}` | public                | Location by id                                                   |
| GET    | `/api/location/my`   | OWNER                 | My locations                                                     |
| POST   | `/api/location`      | OWNER                 | Create a location                                                |
| PUT    | `/api/location/{id}` | OWNER of the location | Update name, address and base price (capacity cannot be changed) |
| DELETE | `/api/location/{id}` | OWNER of the location | Delete a location without reservations                           |

### Reservations

| Method | Endpoint                                 | Access                        | Description                           |
|--------|------------------------------------------|-------------------------------|---------------------------------------|
| POST   | `/api/reservation`                       | CLIENT, OWNER                 | Create a reservation                  |
| GET    | `/api/reservation/my`                    | logged in                     | My reservations                       |
| GET    | `/api/reservation/my-locations`          | OWNER                         | Reservations in my locations          |
| GET    | `/api/reservation/location/{locationId}` | OWNER of the location, ADMIN  | Reservations in a location            |
| GET    | `/api/reservation/{id}`                  | client, location owner, ADMIN | Reservation by id                     |
| GET    | `/api/reservation/{id}/qr-image`         | client                        | QR code as a PNG image                |
| GET    | `/api/reservation/qr/{qrCode}`           | OWNER of the location         | Find a reservation by scanned QR code |
| PATCH  | `/api/reservation/{id}/pay`              | client                        | Pay                                   |
| PATCH  | `/api/reservation/{id}/cancel`           | client, location owner, ADMIN | Cancel                                |
| PATCH  | `/api/reservation/{id}/check-in`         | OWNER of the location         | Luggage dropped off                   |
| PATCH  | `/api/reservation/{id}/complete`         | OWNER of the location         | Luggage picked up                     |

Example request body for `POST /api/reservation`:

```json
{
  "startTime": "2026-12-10T10:00:00",
  "endTime": "2026-12-10T14:00:00",
  "storageLocationId": 1,
  "items": [
    "SUITCASE",
    "BAG"
  ]
}
```

The client is taken from the token, not from the request.

## Reservation lifecycle

```
PENDING ──pay──▶ PENDING (paid) ──check-in──▶ ACTIVE ──complete──▶ COMPLETED
   │
   └──cancel──▶ CANCELLED
```

- A reservation is created as `PENDING` with payment status `PENDING`
- Check-in is possible only after payment
- `PENDING` and `ACTIVE` reservations take up space; `CANCELLED` and `COMPLETED` free it

## Availability: sweep line

Each existing reservation at the location becomes two events: `(start, +items)` and `(end, −items)`. The events are
sorted by time, with end events before start events at the same moment, so a reservation ending at 14:00 does not
overlap one starting at 14:00. Walking through the events while keeping a running sum gives the **peak occupancy** in
the requested period.

A new reservation is accepted if `peak + requested items <= capacity`; otherwise the API returns **409 Conflict**.

## Pricing

```
price       = basePrice × (sum of item coefficients) × days
serviceFee  = luggar.service-fee (stored with the reservation)
totalPrice  = price + serviceFee
```

| Item type   | Coefficient |
|-------------|-------------|
| `BAG`       | 0.5         |
| `SUITCASE`  | 1.0         |
| `ODD_SIZED` | 1.5         |

Days are rounded up, with a minimum of one day. The service fee is saved with each reservation, so changing it later
does not affect existing reservations.

## Error responses

| Status | When                                                                |
|--------|---------------------------------------------------------------------|
| 400    | Invalid request data                                                |
| 401    | Not logged in, invalid token, wrong email or password               |
| 403    | No permission (wrong role or not the owner)                         |
| 404    | Resource not found                                                  |
| 409    | Conflict (no free space, email already used, invalid status change) |

Errors are returned as JSON:

```json
{
  "error": "Not enough free space at this location for the selected period."
}
```

## Project structure

```
src/main/java/com/example/luggar
├── auth          login
├── common        Command/Query interfaces, exceptions and global handler
├── item          luggage items and types
├── location      storage locations
├── reservation   reservations, pricing, QR codes, availability (sweep line)
├── security      JWT, security config, current user
└── user          users and UserValidator
```

Each operation is a separate service class implementing `Command` (changes data) or `Query` (reads data).
