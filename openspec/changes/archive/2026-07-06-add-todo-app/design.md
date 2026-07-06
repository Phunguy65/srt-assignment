## Context

Greenfield Todo List application for an intern assignment. Two deliverables: a Spring Boot 4 backend (Gradle, Java 25) built with pure Clean Architecture (not DDD), and a Next.js + Ant Design frontend. PostgreSQL is the datastore, orchestrated via Docker Compose. Evaluation weighs code organization, edge-case handling, and maintainability over feature count.

Constraints:
- Backend must use pure Clean Architecture: domain layer has zero framework dependencies; dependencies point inward via ports (interfaces).
- Frontend uses Next.js App Router + TypeScript + Ant Design.
- No authentication (out of scope per assignment).

## Goals / Non-Goals

**Goals:**
- Clear layered backend where domain/application are framework-agnostic and infrastructure holds Spring/JPA/REST.
- Complete Todo CRUD + status toggle + filter/search/paginate/sort via REST.
- Structured validation and error responses.
- Responsive frontend with full UI states (loading, error, empty, success).
- Docker Compose one-command startup; unit tests; README.

**Non-Goals:**
- User authentication / authorization.
- Actual cloud deployment (documentation only).
- Real-time updates, offline support, i18n.

## Decisions

### D1: Pure Clean Architecture layering
Three Gradle source sets in one module, package-based separation:
```
com.srt.todo
├── domain          # Todo entity (POJO), enums, TodoRepository port, exceptions
├── application     # Use case interfaces + interactors, DTO-free (uses domain types + commands)
└── infrastructure  # Spring: REST controllers, DTOs+mappers, JPA entities+adapter, config, exception handler
```
- Domain: plain Java, no annotations from Spring/JPA. `Todo` is an immutable-ish POJO; `TodoRepository` is an interface (port).
- Application: use case interfaces (`CreateTodo`, `ListTodos`, `UpdateTodo`, `DeleteTodo`, `ToggleTodoStatus`, `GetTodo`) and their interactor implementations, depending only on domain ports.
- Infrastructure: `TodoController` (REST), request/response DTOs + MapStruct-free manual mappers, `TodoJpaEntity` + `TodoJpaRepository` (Spring Data) + `TodoRepositoryAdapter` implementing the domain port, `@ControllerAdvice` global exception handler, Spring config wiring interactors as beans.

**Why over DDD:** Assignment explicitly requests pure Clean Architecture. Ports/adapters keep domain testable without Spring context.

**Alternative considered:** Multi-module Gradle (separate domain/application/infra modules). Rejected — overkill for assignment size; package separation with an ArchUnit-style discipline is sufficient and simpler to run.

### D2: Todo model
Fields: `id (UUID)`, `title (required, 1–200 chars)`, `description (optional, ≤2000 chars)`, `status (TODO | DONE)`, `priority (LOW | MEDIUM | HIGH)`, `dueDate (optional, LocalDate)`, `createdAt`, `updatedAt` (Instant). UUID chosen over auto-increment to avoid exposing sequential IDs and simplify client-side keys.

### D3: List endpoint contract
`GET /api/todos?status=&search=&priority=&page=0&size=10&sort=createdAt,desc`
- `status` optional filter (TODO/DONE), `search` optional case-insensitive title contains, `priority` optional filter.
- Returns Spring `Page`-shaped JSON: `{ content: [...], page, size, totalElements, totalPages }` (mapped to a stable response DTO, not the raw Spring Page, to avoid leaking framework internals).
- Filtering/search implemented via JPA Specifications in the adapter.

### D4: Error handling
`@RestControllerAdvice` returns a consistent shape:
```
{ "timestamp", "status", "error", "message", "fieldErrors": [{ "field", "message" }] }
```
- `400` on `MethodArgumentNotValidException` / constraint violations (with fieldErrors).
- `404` on domain `TodoNotFoundException`.
- `500` fallback (no stack traces leaked).

### D5: Frontend architecture
- Next.js App Router, single main page. Client components for interactivity.
- Centralized API client (`lib/api.ts`) using `fetch`, base URL from `NEXT_PUBLIC_API_URL`.
- Ant Design: `Table` (server-driven pagination + sort), `Modal` + `Form` for create/edit, `Select` for status/priority filter, `Input.Search` for search, `Popconfirm` for delete, `Tag` for priority, `Switch`/`Checkbox` for status toggle, `message` for feedback.
- State via React hooks; server as source of truth (refetch after mutations). No external state library needed.
- Responsive: AntD `Grid`/responsive Table scroll; layout adapts on small screens.

### D6: Testing
- Backend: JUnit 5 + Mockito for interactors (pure, no Spring). `@WebMvcTest` + MockMvc for controller (validation + error mapping). H2 in-memory for adapter/repository slice tests (`@DataJpaTest`).
- Frontend: `npm run build` + `npm run lint` as the verification gate (no heavy test framework required for assignment scope).

### D7: Docker
`docker-compose.yml` with three services: `postgres` (with healthcheck + volume), `backend` (multi-stage Gradle build → JRE), `frontend` (Next.js standalone output). Backend waits for postgres healthy. Env-driven DB connection.

## Risks / Trade-offs

- [Java 25 + Spring Boot 4 relative newness] → Pin exact plugin/dependency versions; verify `./gradlew build` early in implementation.
- [JPA Specifications add complexity vs. derived queries] → Encapsulated in the adapter behind the port; domain/application unaffected.
- [Exposing Spring Page leaks framework] → Map to explicit `PageResponse<T>` DTO.
- [Next.js standalone Docker output misconfig] → Set `output: "standalone"` in next.config and verify container build.
- [Domain purity erosion] → Keep zero Spring/JPA imports in domain/application packages; enforce by review.

## Migration Plan

Greenfield — no migration. Deployment: `docker compose up --build`. Rollback: `docker compose down`. Schema created via JPA `ddl-auto=update` for dev; README documents switching to Flyway for production as future work.
