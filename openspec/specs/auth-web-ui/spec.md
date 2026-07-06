# auth-web-ui Specification

## Purpose
TBD - created by archiving change add-user-auth. Update Purpose after archive.
## Requirements
### Requirement: Registration screen
The frontend SHALL provide a registration screen with a form for email, username, password, and display name, with client-side validation.

#### Scenario: Successful registration
- **WHEN** a visitor submits the registration form with a valid email, username, display name, and a password of at least 8 characters
- **THEN** the app calls POST /api/auth/register, shows a success message, and navigates the user to the login screen (or logs them in)

#### Scenario: Client-side validation
- **WHEN** a visitor submits the registration form with an invalid email or a password shorter than 8 characters
- **THEN** the form shows validation errors and does not call the API

#### Scenario: Duplicate account error
- **WHEN** the API responds 409 for a duplicate email or username
- **THEN** the form shows the server error message without losing entered field values

### Requirement: Login screen
The frontend SHALL provide a login screen accepting an identifier (email or username) and a password.

#### Scenario: Successful login
- **WHEN** a user submits valid credentials
- **THEN** the app calls POST /api/auth/login, stores the access token in memory, and navigates to the Todo view

#### Scenario: Invalid credentials
- **WHEN** the API responds 401
- **THEN** the login form shows an invalid-credentials message and does not navigate

### Requirement: In-memory access token with refresh cookie
The frontend SHALL keep the access token in memory only (never in localStorage) and rely on the HttpOnly refresh cookie to restore the session.

#### Scenario: Attach access token
- **WHEN** the app makes an authenticated API request
- **THEN** it sends the in-memory access token in the Authorization: Bearer header

#### Scenario: Restore session on load
- **WHEN** the app loads and has no in-memory access token
- **THEN** it attempts POST /api/auth/refresh with credentials included; on success it stores the new access token and shows the authenticated view, otherwise it shows the login screen

### Requirement: Automatic token refresh on expiry
The frontend SHALL transparently refresh the access token when a protected request fails with 401 due to expiry.

#### Scenario: Refresh and retry
- **WHEN** an authenticated request returns 401 and a refresh has not already failed
- **THEN** the app calls POST /api/auth/refresh, and on success retries the original request once with the new access token

#### Scenario: Refresh failure forces re-login
- **WHEN** the refresh request also fails
- **THEN** the app clears the in-memory token and redirects to the login screen

### Requirement: Route protection
The frontend SHALL prevent access to the Todo view for unauthenticated users.

#### Scenario: Unauthenticated access blocked
- **WHEN** an unauthenticated user attempts to view the Todo screen
- **THEN** the app shows or redirects to the login screen instead

#### Scenario: Authenticated access allowed
- **WHEN** an authenticated user opens the app
- **THEN** the Todo screen is shown

### Requirement: Logout control
The frontend SHALL provide a logout control.

#### Scenario: Logout
- **WHEN** the user activates logout
- **THEN** the app calls POST /api/auth/logout, clears the in-memory access token, and redirects to the login screen

### Requirement: Profile screen
The frontend SHALL provide a profile screen to view the profile, update the display name, and change the password.

#### Scenario: Update display name
- **WHEN** the user submits a new display name
- **THEN** the app calls PUT /api/users/me, shows a success message, and reflects the updated name

#### Scenario: Change password
- **WHEN** the user submits current and new passwords with a valid new password
- **THEN** the app calls PUT /api/users/me/password and shows a success message

#### Scenario: Change password validation error
- **WHEN** the API responds with a wrong-current-password or short-new-password error
- **THEN** the form shows the corresponding error message

