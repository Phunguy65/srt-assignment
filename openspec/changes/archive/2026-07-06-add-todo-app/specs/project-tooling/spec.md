## ADDED Requirements

### Requirement: Docker Compose orchestration
The project SHALL provide a Docker Compose configuration that starts the database, backend, and frontend together.

#### Scenario: One-command startup
- **WHEN** a developer runs `docker compose up --build`
- **THEN** PostgreSQL, the backend API, and the frontend all start, with the backend connecting to PostgreSQL and the frontend reaching the backend

#### Scenario: Backend waits for database
- **WHEN** the stack starts
- **THEN** the backend only starts serving after PostgreSQL reports healthy

### Requirement: Backend unit tests
The backend SHALL include unit tests covering use case logic and controller behavior including validation and error mapping.

#### Scenario: Use case tests pass
- **WHEN** `./gradlew test` runs
- **THEN** interactor unit tests (with mocked repository port) and controller tests (validation + error mapping) pass

### Requirement: Documentation
The project SHALL include a README explaining how to run the project locally, via Docker, and guidance for online deployment.

#### Scenario: README completeness
- **WHEN** a reader opens README.md
- **THEN** it documents prerequisites, local run steps for backend and frontend, Docker Compose run steps, API overview, and deployment guidance

### Requirement: Build verification
Both projects SHALL build cleanly with their standard tooling.

#### Scenario: Backend build
- **WHEN** `./gradlew build` runs
- **THEN** it compiles and passes tests without errors

#### Scenario: Frontend build
- **WHEN** `npm run build` and `npm run lint` run in the frontend
- **THEN** they complete without errors
