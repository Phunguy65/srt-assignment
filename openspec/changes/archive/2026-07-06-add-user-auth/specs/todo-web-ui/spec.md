## MODIFIED Requirements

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
