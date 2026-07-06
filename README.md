# Todo List Application

A full-stack Todo List application built with a Spring Boot 4 backend (pure Clean Architecture) and a Next.js + Ant Design frontend, backed by PostgreSQL and orchestrated with Docker Compose.

## Features

- Create, list, edit, delete, and toggle completion of Todos.
- Server-side pagination, sorting, status/priority filtering, and case-insensitive title search.
- Bean Validation with structured JSON error responses.
- Responsive UI with loading, error, empty, and success states.

## Tech Stack

| Layer    | Technology                                         |
| -------- | -------------------------------------------------- |
| Backend  | Java 25, Spring Boot 4, Spring Data JPA, Gradle    |
| Frontend | Next.js (App Router), TypeScript, Ant Design       |
| Database | PostgreSQL                                         |
| Tooling  | Docker Compose, JUnit 5, Mockito                   |

## Architecture

The backend follows pure Clean Architecture with package-based layering:

```
com.srt.todo
├── domain          # POJOs, enums, repository port, exceptions (no framework imports)
├── application     # Use case interfaces + interactors (depend only on domain ports)
└── infrastructure  # Spring REST controllers, DTOs, JPA adapter, config, exception handler
```

Dependencies point inward. The domain layer defines a `TodoRepository` port that a JPA-backed adapter implements in the infrastructure layer.

## Prerequisites

- Java 25 (for local backend runs)
- Node.js 22+ and npm (for local frontend runs)
- Docker and Docker Compose (for containerized runs)
- PostgreSQL 17 (only if running the backend locally without Docker)

## Environment Variables

Copy `.env.example` to `.env` and adjust as needed.

| Variable              | Default                 | Description                             |
| --------------------- | ----------------------- | --------------------------------------- |
| `POSTGRES_DB`         | `todo`                  | Database name                           |
| `POSTGRES_USER`       | `todo`                  | Database user                           |
| `POSTGRES_PASSWORD`   | `todo`                  | Database password                       |
| `POSTGRES_PORT`       | `5432`                  | Host port mapped to PostgreSQL          |
| `BACKEND_PORT`        | `8080`                  | Host port mapped to the backend         |
| `FRONTEND_PORT`       | `3000`                  | Host port mapped to the frontend        |
| `FRONTEND_ORIGIN`     | `http://localhost:3000` | Allowed CORS origin for the backend     |
| `NEXT_PUBLIC_API_URL` | `http://localhost:8080` | Backend base URL used by the browser    |

The backend also reads `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`, which Docker Compose sets automatically.

## Running Locally

### Backend

Start a PostgreSQL instance and export connection variables (or rely on the defaults matching a local `todo`/`todo`/`todo` database), then run:

```bash
cd backend
./gradlew bootRun
```

The API is served at `http://localhost:8080/api/todos`.

### Frontend

```bash
cd frontend
cp .env.example .env.local   # optional; defaults to http://localhost:8080
npm install
npm run dev
```

The UI is served at `http://localhost:3000`.

## Running with Docker Compose

From the repository root:

```bash
cp .env.example .env
docker compose up --build
```

This starts three services:

- `postgres` — PostgreSQL with a healthcheck and a named volume for persistence.
- `backend` — Spring Boot API, which starts only after PostgreSQL reports healthy.
- `frontend` — Next.js standalone server.

Once running:

- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8080/api/todos`

Stop the stack with:

```bash
docker compose down          # keep data
docker compose down -v       # also remove the database volume
```

## Seeding Test Data

`scripts/seed-test-account.sql` creates a test account with 100 todos to exercise
server-side pagination (10 pages at the default size of 10). Statuses and priorities
are interleaved so status/priority filtering can be tested alongside pagination.

Test account credentials:

| Field    | Value                |
| -------- | -------------------- |
| Email    | `tester@example.com` |
| Username | `tester`             |
| Password | `Password123!`       |

Run the seed (Docker Compose Postgres):

```bash
docker compose exec -T postgres psql -U todo -d todo < scripts/seed-test-account.sql
```

Run the seed (local Postgres):

```bash
psql "postgresql://todo:todo@localhost:5432/todo" -f scripts/seed-test-account.sql
```

The script is idempotent: it upserts the user and replaces that user's todos, so it
always results in exactly 100 todos no matter how many times you run it. The seeded
credentials are for local development and testing only.

## API Overview

Base URL: `/api/todos`

| Method   | Path                     | Description                                  | Success |
| -------- | ------------------------ | -------------------------------------------- | ------- |
| `GET`    | `/api/todos`             | List Todos (filter, search, paginate, sort)  | 200     |
| `GET`    | `/api/todos/{id}`        | Retrieve a single Todo                       | 200     |
| `POST`   | `/api/todos`             | Create a Todo                                | 201     |
| `PUT`    | `/api/todos/{id}`        | Update a Todo                                | 200     |
| `PATCH`  | `/api/todos/{id}/status` | Toggle status between TODO and DONE          | 200     |
| `DELETE` | `/api/todos/{id}`        | Delete a Todo                                | 204     |

### List query parameters

| Parameter  | Type   | Default          | Description                               |
| ---------- | ------ | ---------------- | ----------------------------------------- |
| `status`   | enum   | —                | Filter by `TODO` or `DONE`                |
| `priority` | enum   | —                | Filter by `LOW`, `MEDIUM`, or `HIGH`      |
| `search`   | string | —                | Case-insensitive title contains           |
| `page`     | int    | `0`              | Zero-based page index                     |
| `size`     | int    | `10`             | Page size                                 |
| `sort`     | string | `createdAt,desc` | `field,direction` (e.g. `title,asc`)      |

### Response shapes

List response:

```json
{
  "content": [
    {
      "id": "uuid",
      "title": "string",
      "description": "string | null",
      "status": "TODO | DONE",
      "priority": "LOW | MEDIUM | HIGH",
      "dueDate": "YYYY-MM-DD | null",
      "createdAt": "ISO-8601 instant",
      "updatedAt": "ISO-8601 instant"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

Error response:

```json
{
  "timestamp": "ISO-8601 instant",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": [{ "field": "title", "message": "Title must not be blank" }]
}
```

## Testing and Build Verification

Backend:

```bash
cd backend
./gradlew build test
```

Frontend:

```bash
cd frontend
npm run build
npm run lint
```

## Online Deployment Guidance

The application is deployment-ready via its Docker images. A typical cloud deployment:

1. **Database** — Provision a managed PostgreSQL instance (for example AWS RDS, Google Cloud SQL, or Neon). Note its host, database name, user, and password.
2. **Backend** — Build and push `backend/Dockerfile` to a container registry, then deploy it to a container platform (AWS ECS/Fargate, Google Cloud Run, Render, Railway, or Fly.io). Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and `TODO_CORS_ALLOWED_ORIGIN` (the public frontend URL) as environment variables.
3. **Frontend** — Build `frontend/Dockerfile` with `--build-arg NEXT_PUBLIC_API_URL=<public backend URL>` since the value is inlined at build time, then deploy the image. Alternatively, deploy to Vercel and set `NEXT_PUBLIC_API_URL` in the project settings.
4. **CORS** — Ensure `TODO_CORS_ALLOWED_ORIGIN` on the backend matches the deployed frontend origin.
5. **Schema** — The backend uses Hibernate `ddl-auto=update` for convenience. For production, switch to a managed migration tool such as Flyway or Liquibase.
