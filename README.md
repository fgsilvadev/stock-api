# Stock API

Stock control REST API with Java and Spring Boot.

## Tech Stack

- Java
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Docker
- JUnit
- Mockito
- AssertJ

## Prerequisites

- Java 25 (or the version set in pom.xml)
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
   {"status":"UP"}
   ```

4. Run the tests (the database from step 1 must be running)

```bash
./mvnw test
```

## Managing the Database

| Command | What it does |
|---|---|
| docker compose up -d | Start the database in the background |
| docker compose ps | Show the container status |
| docker compose logs -f postgres | Follow the database logs |
| docker compose stop | Stop the database and keep the data |
| docker compose down | Remove the container and keep the data |
| docker compose down -v | Remove the container *and delete all data* |

Open a psql session:

```bash
docker compose exec postgres psql -U stock -d stockdb
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/products` | Create a product |
| `GET` | `/api/products` | List all products |
| `GET` | `/api/products/{id}` | Get a product by id |
| `PUT` | `/api/products/{id}` | Update a product |
| `DELETE` | `/api/products/{id}` | Delete a product |
| `PATCH` | `/api/products/{id}/stock` | Adjust stock (positive adds, negative removes) |

## Error Responses

Errors follow the [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) Problem Details format.

| Status | When |
|---|---|
| `400 Bad Request` | Invalid fields or malformed JSON |
| `404 Not Found` | Product does not exist |
| `409 Conflict` | Duplicate SKU or insufficient stock |
