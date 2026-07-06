# Implementation Tasks

## 1. Backend scaffold

- [x] 1.1 Initialize Spring Boot 4 Gradle project in `backend/` via Spring CLI (deps: web, data-jpa, validation, postgresql, h2, actuator)
- [x] 1.2 Configure `build.gradle` (Java 25 toolchain, test deps: JUnit 5, Mockito, spring-boot-starter-test)
- [x] 1.3 Create base package structure `com.srt.todo.{domain,application,infrastructure}`
- [x] 1.4 Add `application.yml` (postgres via env vars) and `application-test.yml` (H2) ← (verify: app boots, no domain/application import of Spring or JPA)

## 2. Domain layer

- [x] 2.1 Create `Todo` POJO (id, title, description, status, priority, dueDate, createdAt, updatedAt) with factory/update helpers
- [x] 2.2 Create `TodoStatus` and `Priority` enums
- [x] 2.3 Create `TodoRepository` port interface (save, findById, deleteById, existsById, search with filter/paging)
- [x] 2.4 Create `TodoNotFoundException` and domain query/command value objects (`TodoQuery`, `Page`/`PageResult`) ← (verify: domain package has zero framework imports)

## 3. Application layer

- [x] 3.1 Define use case interfaces: `CreateTodo`, `GetTodo`, `ListTodos`, `UpdateTodo`, `ToggleTodoStatus`, `DeleteTodo`
- [x] 3.2 Implement interactors depending only on `TodoRepository` port, enforcing business rules (status defaults, timestamp refresh, not-found handling)
- [x] 3.3 Define command inputs for create/update ← (verify: interactors testable without Spring context)

## 4. Infrastructure — persistence

- [x] 4.1 Create `TodoJpaEntity` + enum mappings
- [x] 4.2 Create Spring Data `TodoJpaRepository` with `JpaSpecificationExecutor`
- [x] 4.3 Create `TodoSpecifications` (status, priority, title contains ignore-case)
- [x] 4.4 Create `TodoRepositoryAdapter` implementing domain `TodoRepository`, mapping entity<->domain and Spring Page<->domain PageResult ← (verify: adapter implements port, mapping correct)

## 5. Infrastructure — web

- [x] 5.1 Create request/response DTOs (`CreateTodoRequest`, `UpdateTodoRequest`, `TodoResponse`, `PageResponse`) with Bean Validation annotations
- [x] 5.2 Create manual mappers between DTOs and domain types
- [x] 5.3 Create `TodoController` with endpoints: GET list (filter/search/paginate/sort), GET by id, POST, PUT, PATCH status, DELETE
- [x] 5.4 Create `@RestControllerAdvice` global exception handler (400 validation w/ fieldErrors, 404 not-found, 500 fallback, no stack traces)
- [x] 5.5 Configure beans wiring interactors + adapter; enable CORS for frontend origin ← (verify: all endpoints match spec scenarios, error shapes consistent)

## 6. Backend tests

- [x] 6.1 Unit test interactors with mocked `TodoRepository` (create, update, toggle, delete, not-found paths)
- [x] 6.2 `@WebMvcTest` controller tests (validation 400 + fieldErrors, 404 mapping, happy paths)
- [x] 6.3 `@DataJpaTest` adapter test with H2 (search/filter/paging) ← (verify: `./gradlew build test` green)

## 7. Frontend scaffold

- [x] 7.1 Initialize Next.js (App Router, TypeScript) in `frontend/` via create-next-app
- [x] 7.2 Install and configure Ant Design (registry provider for App Router SSR)
- [x] 7.3 Set `output: "standalone"` in next.config; add `NEXT_PUBLIC_API_URL` env handling
- [x] 7.4 Define TypeScript types for Todo, enums, page response ← (verify: `npm run dev` renders base page)

## 8. Frontend features

- [x] 8.1 Create centralized API client (`lib/api.ts`) for all Todo endpoints with error handling
- [x] 8.2 Build Todo table (server-driven pagination + sort, priority Tag, due date, status control)
- [x] 8.3 Build create/edit Modal + Form with client-side validation
- [x] 8.4 Add delete Popconfirm, status toggle, status/priority filter Select, title Input.Search
- [x] 8.5 Wire loading/error/empty states and success `message` feedback; ensure responsive layout ← (verify: all todo-web-ui scenarios satisfied)

## 9. Docker & docs

- [x] 9.1 Create `backend/Dockerfile` (multi-stage Gradle build → JRE runtime)
- [x] 9.2 Create `frontend/Dockerfile` (multi-stage, Next.js standalone)
- [x] 9.3 Create `docker-compose.yml` (postgres w/ healthcheck + volume, backend depends_on healthy, frontend) + `.env.example`
- [x] 9.4 Write root `README.md` (prerequisites, local run, docker run, API overview, deployment guidance) ← (verify: `docker compose config` valid, README covers all run modes)

## 10. Final verification

- [x] 10.1 Run `./gradlew build test` — all green
- [x] 10.2 Run frontend `npm run build` && `npm run lint` — no errors ← (verify: both build gates pass end-to-end)
