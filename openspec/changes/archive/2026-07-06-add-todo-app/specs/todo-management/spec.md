## ADDED Requirements

### Requirement: Create Todo
The system SHALL allow a client to create a Todo by providing a title and optional description, priority, and due date. The system MUST validate input and reject invalid data.

#### Scenario: Successful creation
- **WHEN** a client sends POST /api/todos with a valid title (1–200 chars) and optional fields
- **THEN** the system persists the Todo with status TODO, a generated UUID id, and createdAt/updatedAt timestamps, and responds 201 with the created Todo

#### Scenario: Missing title
- **WHEN** a client sends POST /api/todos with a blank or missing title
- **THEN** the system responds 400 with a fieldErrors entry for "title"

#### Scenario: Title too long
- **WHEN** a client sends POST /api/todos with a title longer than 200 characters
- **THEN** the system responds 400 with a fieldErrors entry for "title"

#### Scenario: Invalid priority
- **WHEN** a client sends POST /api/todos with a priority not in {LOW, MEDIUM, HIGH}
- **THEN** the system responds 400 with an error describing the invalid value

### Requirement: List Todos with filter, search, pagination, and sort
The system SHALL return a paginated list of Todos and MUST support filtering by status and priority, case-insensitive search by title, and sorting.

#### Scenario: Default listing
- **WHEN** a client sends GET /api/todos with no parameters
- **THEN** the system responds 200 with a page of Todos including content, page, size, totalElements, and totalPages

#### Scenario: Filter by status
- **WHEN** a client sends GET /api/todos?status=DONE
- **THEN** the system responds 200 with only Todos whose status is DONE

#### Scenario: Search by title
- **WHEN** a client sends GET /api/todos?search=report
- **THEN** the system responds 200 with only Todos whose title contains "report" case-insensitively

#### Scenario: Pagination and sorting
- **WHEN** a client sends GET /api/todos?page=1&size=5&sort=createdAt,desc
- **THEN** the system responds 200 with the second page of 5 Todos ordered by createdAt descending

### Requirement: Retrieve a single Todo
The system SHALL return a single Todo by its id.

#### Scenario: Existing Todo
- **WHEN** a client sends GET /api/todos/{id} for an existing id
- **THEN** the system responds 200 with the Todo

#### Scenario: Missing Todo
- **WHEN** a client sends GET /api/todos/{id} for a non-existent id
- **THEN** the system responds 404 with an error message

### Requirement: Update Todo
The system SHALL allow updating a Todo's title, description, priority, due date, and status. The system MUST validate input and reject unknown ids.

#### Scenario: Successful update
- **WHEN** a client sends PUT /api/todos/{id} with valid fields for an existing Todo
- **THEN** the system updates the Todo, refreshes updatedAt, and responds 200 with the updated Todo

#### Scenario: Update non-existent Todo
- **WHEN** a client sends PUT /api/todos/{id} for a non-existent id
- **THEN** the system responds 404 with an error message

#### Scenario: Invalid update payload
- **WHEN** a client sends PUT /api/todos/{id} with a blank title
- **THEN** the system responds 400 with a fieldErrors entry for "title"

### Requirement: Toggle Todo status
The system SHALL allow toggling a Todo between TODO and DONE.

#### Scenario: Toggle completion
- **WHEN** a client sends PATCH /api/todos/{id}/status for an existing Todo
- **THEN** the system flips the status between TODO and DONE, refreshes updatedAt, and responds 200 with the updated Todo

#### Scenario: Toggle non-existent Todo
- **WHEN** a client sends PATCH /api/todos/{id}/status for a non-existent id
- **THEN** the system responds 404 with an error message

### Requirement: Delete Todo
The system SHALL allow deleting a Todo by id.

#### Scenario: Successful deletion
- **WHEN** a client sends DELETE /api/todos/{id} for an existing Todo
- **THEN** the system removes the Todo and responds 204

#### Scenario: Delete non-existent Todo
- **WHEN** a client sends DELETE /api/todos/{id} for a non-existent id
- **THEN** the system responds 404 with an error message

### Requirement: Clean Architecture layering
The backend SHALL enforce pure Clean Architecture: the domain and application layers MUST NOT depend on any web or persistence framework, and dependencies MUST point inward through ports.

#### Scenario: Domain independence
- **WHEN** the domain layer is inspected
- **THEN** it contains no imports from Spring or JPA packages and defines the TodoRepository as an interface (port)

#### Scenario: Adapter implements port
- **WHEN** the infrastructure layer is inspected
- **THEN** a JPA-backed adapter implements the domain TodoRepository port and use case interactors depend only on the port

### Requirement: Structured error responses
The system SHALL return errors in a consistent JSON structure and MUST NOT leak stack traces.

#### Scenario: Validation error shape
- **WHEN** any request fails validation
- **THEN** the response body contains timestamp, status, error, message, and a fieldErrors array

#### Scenario: Not found error shape
- **WHEN** a resource is not found
- **THEN** the response body contains timestamp, status 404, error, and message, without a stack trace
