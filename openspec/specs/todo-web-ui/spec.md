# Capability: todo-web-ui

## Purpose
Provide a React/TypeScript frontend for managing Todo items — list, create, edit, delete, toggle status, filter, search, and respond to layout requirements.
## Requirements
### Requirement: Display Todo list
The frontend SHALL display the authenticated user's Todos in a paginated, sortable table showing title, status, priority, due date, and actions.

#### Scenario: Populated list
- **WHEN** an authenticated user opens the Todo view and they own Todos
- **THEN** a table renders the user's Todos with pagination controls and sortable columns

#### Scenario: Empty list
- **WHEN** an authenticated user opens the Todo view and no owned Todos match
- **THEN** an empty state is shown instead of an empty table body

#### Scenario: Loading state
- **WHEN** Todos are being fetched
- **THEN** a loading indicator is shown

#### Scenario: Fetch error
- **WHEN** the API request fails for a reason other than authentication
- **THEN** an error message is shown with the ability to retry

#### Scenario: Session expired during fetch
- **WHEN** the Todo list request returns 401 and the session cannot be refreshed
- **THEN** the app redirects to the login screen instead of showing a generic error

### Requirement: Create Todo via UI
The frontend SHALL allow creating a Todo through a modal form with client-side validation.

#### Scenario: Open and submit create form
- **WHEN** the user clicks "Add" and submits a valid title
- **THEN** the Todo is created via the API, the modal closes, a success message appears, and the list refreshes

#### Scenario: Client-side validation
- **WHEN** the user submits the create form with an empty title
- **THEN** the form shows a validation error and does not call the API

### Requirement: Edit Todo via UI
The frontend SHALL allow editing an existing Todo through a modal form pre-filled with its current values.

#### Scenario: Edit and save
- **WHEN** the user clicks edit on a Todo, changes fields, and saves valid data
- **THEN** the Todo is updated via the API, a success message appears, and the list refreshes

### Requirement: Delete Todo via UI
The frontend SHALL allow deleting a Todo with a confirmation prompt.

#### Scenario: Confirm delete
- **WHEN** the user clicks delete and confirms
- **THEN** the Todo is removed via the API, a success message appears, and the list refreshes

#### Scenario: Cancel delete
- **WHEN** the user clicks delete and cancels
- **THEN** no request is sent and the Todo remains

### Requirement: Toggle status via UI
The frontend SHALL allow toggling a Todo's completion status directly from the list.

#### Scenario: Toggle from list
- **WHEN** the user toggles a Todo's status control
- **THEN** the status is updated via the API and the row reflects the new status

### Requirement: Filter and search via UI
The frontend SHALL allow filtering by status and priority and searching by title, driving server-side queries.

#### Scenario: Filter by status
- **WHEN** the user selects a status filter
- **THEN** the list refetches showing only matching Todos and pagination resets to the first page

#### Scenario: Search by title
- **WHEN** the user enters a search term
- **THEN** the list refetches showing only Todos whose title matches

### Requirement: Responsive layout
The frontend SHALL be usable on both desktop and mobile viewport widths.

#### Scenario: Small viewport
- **WHEN** the app is viewed on a narrow screen
- **THEN** the layout and table remain usable without horizontal overflow breaking the page

