# Wiremit Transfer Service

A Spring Boot REST API for managing customer transfers to saved recipients.

## Requirements

- Docker
- Docker Compose

No local PostgreSQL, Java or Maven installation is required to run the application using Docker.

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/tinashegomo/wiremit-transfer-service.git
cd wiremit-transfer-service/backend
```

### 2. Configure environment variables

Copy the example environment file:

**Linux/macOS:**

```bash
cp .env.example .env
```

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

The example values are provided for local development. You can change the database password in `.env`, but make sure `POSTGRES_PASSWORD` and `DB_PASSWORD` have the same value.

The `.env` file contains local configuration and should not be committed to GitHub. The `.env.example` file is included in the repository so other developers can create their own environment file.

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

```text
http://localhost:8080
```

Health check:

```text
GET http://localhost:8080/health
```

Expected response:

```json
{
  "status": "ok"
}
```

### 5. Stop the application

To stop the containers:

```bash
docker compose down
```

To stop the containers and remove the database volume, resetting all database data:

```bash
docker compose down -v
```

**Note:** Database schema and sample data are loaded when PostgreSQL creates a new database volume. If you already have an existing volume, the initialization scripts will not run again automatically.

## Running Tests

To run the Maven test suite locally:

```bash
mvn clean verify
```

To build the API Docker image (which also runs the tests through the Dockerfile):

```bash
docker compose build api
```

The project includes automated tests for transfer creation, validation, cancellation, fee calculation, customer management, recipient management and the health endpoint.

GitHub Actions automatically runs the test suite on every push and pull request.

## Database Queries

The following SQL files are available in `src/main/resources`:

- `schema.sql` - Creates the database tables, relationships and constraints.
- `data.sql` - Inserts sample customers, recipients and transfers.
- `queries.sql` - Contains the reporting queries required for the assessment.

The schema and sample data are automatically loaded when PostgreSQL creates a new database volume.

## Future Improvements

If I had more time to continue developing this project, I would:

- **Build a React.js frontend:** Create a simple, user-friendly interface where customers can manage recipients, create transfers and view their transfer history.
- **Add authentication:** Use Spring Security and JWT so customers can securely access their accounts and only see their own information.
- **Improve transfer processing:** Add proper payment confirmation and handling for successful and failed transfers.
- **Integrate a payment provider:** Allow customers to make actual payments instead of only recording transfer requests.
- **Add more tests:** Write integration tests to check how the API works with a real PostgreSQL database.
- **Add API documentation:** Use Swagger/OpenAPI to make the endpoints easier to understand and test.
- **Improve monitoring and logging:** Make it easier to track errors and understand what is happening inside the application.
- **Improve security and reliability:** Add protection against duplicate transfer requests and improve how sensitive configuration is managed.