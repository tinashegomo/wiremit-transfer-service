
# Wiremit Transfer Service

A Spring Boot REST API for managing customer transfers to saved recipients.

## Requirements

- Docker
- Docker Compose

No local PostgreSQL or Java installation is required to run the application using Docker.

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/tinashegomo/wiremit-transfer-service.git
cd backend
```

### 2. Configure environment variables

Copy the example environment file:

```bash
cp .env.example .env
```

On Windows PowerShell, use:

```powershell
Copy-Item .env.example .env
```

The example values are suitable for local development.
Change them if necessary.

### 3. Start the application

Run:

```bash
docker compose up --build
```

Docker will:

- Download the PostgreSQL image if necessary.
- Build the Spring Boot API image.
- Create the PostgreSQL database.
- Execute the database schema.
- Insert sample data.
- Start the API after the database becomes healthy.

### 4. Access the API

Base URL:

http://localhost:8080

Health check:

GET http://localhost:8080/health

### 5. Stop the application

```bash
docker compose down
```

To remove the database volume and reset all database data:

```bash
docker compose down -v
```

## Running Tests

To run the Maven test suite locally:

```bash
mvn clean verify
```

To run the tests inside the Docker build:

```bash
docker compose build api
```

GitHub Actions automatically runs the test suite on every push and pull request.

## Database Queries

The following SQL files are available in `src/main/resources`:

- `schema.sql` - Database tables, relationships and constraints.
- `data.sql` - Sample customers, recipients and transfers.
- `queries.sql` - Assessment reporting queries.

The schema and sample data are automatically loaded when PostgreSQL creates a new database volume.

## Future Improvements

- Add customer authentication and authorisation.
- Add transfer processing and payment gateway integration.
- Add stronger integration and security tests.
- Add API documentation using Swagger/OpenAPI.
- Introduce structured logging and monitoring.
