## Why

The intern assignment requires a Todo List application demonstrating problem-solving, clean code organization, and robust handling of edge cases. A full-stack implementation with a Spring Boot backend (pure Clean Architecture) and a Next.js + Ant Design frontend showcases layered design, input validation, and a responsive UI while satisfying every required and encouraged criterion in the brief.

## What Changes

- Create a Spring Boot 4 (Gradle) backend organized in pure Clean Architecture layers (domain, application, infrastructure).
- Expose a REST API for Todo management: list (with pagination, sorting, status filter, title search), create, update, delete, and toggle completion status.
- Persist Todos in PostgreSQL via a JPA adapter that implements a domain-defined repository port.
- Validate all inbound data with Bean Validation and return structured JSON errors through a centralized exception handler (400 for validation, 404 for missing resource).
- Create a Next.js (App Router, TypeScript) + Ant Design frontend that lists Todos in a paginated/sortable table, supports create/edit via modal form, delete with confirmation, status toggle, status filtering, and title search, with loading/error/empty states and a responsive layout.
- Add Docker Compose orchestration for PostgreSQL, backend, and frontend.
- Add unit tests (JUnit 5 + Mockito for use cases, MockMvc for controllers) and frontend build/lint verification.
- Write a README covering local run, Docker run, and online deployment guidance.

## Capabilities

### New Capabilities
- `todo-management`: Backend REST API and domain/application logic for creating, listing (filter/search/paginate/sort), editing, deleting, and toggling completion of Todo items, including validation and structured error handling.
- `todo-web-ui`: Next.js + Ant Design frontend for viewing, creating, editing, deleting, filtering, searching, and toggling Todos with responsive layout and complete UI states.
- `project-tooling`: Docker Compose orchestration, unit test setup, and README documentation for running and deploying the full stack.

### Modified Capabilities
<!-- None — greenfield project -->

## Impact

- New `backend/` Gradle project (Spring Boot 4, Java 25, Spring Web, Spring Data JPA, Validation, PostgreSQL driver, H2 for tests).
- New `frontend/` Next.js project (TypeScript, Ant Design, App Router).
- New `docker-compose.yml`, `backend/Dockerfile`, `frontend/Dockerfile`.
- New `README.md` at repository root.
- No existing code affected (greenfield).
