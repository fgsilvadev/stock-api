# Stock API

![CI](https://github.com/fgsilvadev/stock-api/actions/workflows/ci.yml/badge.svg)

Stock control REST API with Java and Spring Boot.

## Features

- Full CRUD for products
- Stock adjustment that never allows a negative quantity
- Unique SKU per product
- Request validation and standardized error responses (RFC 9457)
- Unit tests for the service layer
- Continuous integration with GitHub Actions

## Tech Stack

- Java 25
- Spring Boot (Web, Data JPA, Validation)
- PostgreSQL
- Docker and Docker Compose
- JUnit 5, Mockito and AssertJ
- Maven
- GitHub Actions

## Project Structure

```
src/main/java/io/github/fgsilvadev/stockapi
├── controller   # HTTP endpoints
├── dto          # request and response records
├── entity       # JPA entities
├── exception    # business exceptions and global handler
├── repository   # Spring Data repositories
└── service      # business rules
```

## Prerequisites

- Java 25
- Docker and Docker Compose

## Getting Started

1. Start the database:

   ```bash
   docker compose up -d
   ```

2. Run the application:

   ```bash
   ./mvnw spring-boot:run
   ```

3. Check that the API is running:

   ```bash
   curl -w "\n" http://localhost:8080/api/health
   ```

   Expected response:

   ```json
   {"status":"up"}
   ```

4. Run the tests (the database from step 1 must be running)

   ```bash
   ./mvnw test
   ```

The database must be running because one test loads the full application context.
The service tests use Mockito and do not touch the database.

## Managing the Database

| Command | What it does |
|---|---|
| docker compose up -d | Start the database in the background |
| docker compose ps | Show the container status |
| docker compose logs -f postgres | Follow the database logs |
| docker compose stop | Stop the database and keep the data |
| docker compose down | Remove the container and keep the data |
| docker compose down -v | Remove the container *and delete all data* |

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/products` | Create a product |
| `GET` | `/api/products` | List all products |
| `GET` | `/api/products/{id}` | Get a product by id |
| `PUT` | `/api/products/{id}` | Update a product |
| `DELETE` | `/api/products/{id}` | Delete a product |
| `PATCH` | `/api/products/{id}/stock` | Adjust stock (positive adds, negative removes) |

### Examples

Create a product:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Keyboard","sku":"SKU-001","price":199.90,"quantity":10}' -w "\n"
```

Response (`201 Created`):

```json
{
  "id": 1,
  "name": "Keyboard",
  "sku": "SKU-001",
  "price": 199.90,
  "quantity": 10
}
```

Remove 3 units from stock:

```bash
curl -X PATCH http://localhost:8080/api/products/1/stock \
  -H "Content-Type: application/json" \
  -d '{"amount":-3}' -w "\n"
```

## Error Responses

Errors follow the [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) Problem Details format.

| Status | When |
|---|---|
| `400 Bad Request` | Invalid fields or malformed JSON |
| `404 Not Found` | Product does not exist |
| `409 Conflict` | Duplicate SKU or insufficient stock |

Example (`400 Bad Request`):

```json
{
  "detail": "Validation failed",
  "status": 400,
  "title": "Invalid request",
  "errors": {
    "name": "must not be blank"
  }
}
```

## Continuous Integration

Every push and pull request to `main` runs the build and all tests on GitHub Actions,
using a PostgreSQL service container.
See [`.github/workflows/ci.yml`](.github/workflows/ci.yml).