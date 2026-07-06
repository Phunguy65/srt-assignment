# user-auth Specification

## Purpose
TBD - created by archiving change add-user-auth. Update Purpose after archive.
## Requirements
### Requirement: User registration
The system SHALL allow a visitor to register by providing an email, a username, and a password. The system MUST validate input, enforce a minimum password length of 8 characters, store only a BCrypt hash of the password, and reject duplicate email or username.

#### Scenario: Successful registration
- **WHEN** a visitor sends POST /api/auth/register with a valid email, a unique username, and a password of at least 8 characters
- **THEN** the system persists the user with a generated UUID id and a BCrypt-hashed password, and responds 201 with the user's id, email, username, and display name (never the password or hash)

#### Scenario: Missing or invalid email
- **WHEN** a visitor sends POST /api/auth/register with a blank or malformed email
- **THEN** the system responds 400 with a fieldErrors entry for "email"

#### Scenario: Missing username
- **WHEN** a visitor sends POST /api/auth/register with a blank username
- **THEN** the system responds 400 with a fieldErrors entry for "username"

#### Scenario: Password too short
- **WHEN** a visitor sends POST /api/auth/register with a password shorter than 8 characters
- **THEN** the system responds 400 with a fieldErrors entry for "password"

#### Scenario: Duplicate email
- **WHEN** a visitor sends POST /api/auth/register with an email already registered
- **THEN** the system responds 409 with an error message and does not create a user

#### Scenario: Duplicate username
- **WHEN** a visitor sends POST /api/auth/register with a username already registered
- **THEN** the system responds 409 with an error message and does not create a user

### Requirement: User login
The system SHALL allow a registered user to log in with an identifier (matching either email or username) and a password. On success it MUST issue a short-lived access token as a signed JWT (HS256) and a refresh token delivered as an HttpOnly SameSite=Strict cookie.

#### Scenario: Successful login by email
- **WHEN** a user sends POST /api/auth/login with an identifier equal to their email and the correct password
- **THEN** the system responds 200 with an access token and its expiry in the body, and sets an HttpOnly SameSite=Strict refresh-token cookie scoped to /api/auth

#### Scenario: Successful login by username
- **WHEN** a user sends POST /api/auth/login with an identifier equal to their username and the correct password
- **THEN** the system responds 200 with an access token and sets the refresh-token cookie

#### Scenario: Wrong password
- **WHEN** a user sends POST /api/auth/login with a valid identifier but an incorrect password
- **THEN** the system responds 401 with a generic invalid-credentials message and issues no tokens

#### Scenario: Unknown identifier
- **WHEN** a request sends POST /api/auth/login with an identifier that matches no user
- **THEN** the system responds 401 with a generic invalid-credentials message and issues no tokens

### Requirement: Access token issuance and validation
The system SHALL issue JWT access tokens signed with HMAC HS256 whose subject claim is the user's UUID, and MUST validate the Authorization: Bearer access token on every protected endpoint.

#### Scenario: Access with valid token
- **WHEN** a client calls a protected endpoint with a valid, unexpired Bearer access token
- **THEN** the system authorizes the request and resolves the current user from the token subject claim

#### Scenario: Access without token
- **WHEN** a client calls a protected endpoint with no Authorization header
- **THEN** the system responds 401

#### Scenario: Access with expired or invalid token
- **WHEN** a client calls a protected endpoint with an expired or malformed Bearer token
- **THEN** the system responds 401

### Requirement: Token refresh
The system SHALL issue a new access token when presented with a valid refresh token from the HttpOnly cookie.

#### Scenario: Successful refresh
- **WHEN** a client sends POST /api/auth/refresh with a valid, unexpired refresh-token cookie
- **THEN** the system responds 200 with a new access token and its expiry

#### Scenario: Missing refresh cookie
- **WHEN** a client sends POST /api/auth/refresh with no refresh-token cookie
- **THEN** the system responds 401

#### Scenario: Expired or invalid refresh token
- **WHEN** a client sends POST /api/auth/refresh with an expired or malformed refresh-token cookie
- **THEN** the system responds 401

### Requirement: Logout
The system SHALL allow a client to log out by clearing the refresh-token cookie.

#### Scenario: Logout clears cookie
- **WHEN** a client sends POST /api/auth/logout
- **THEN** the system responds 200 (or 204) and sets the refresh-token cookie to an expired value, so subsequent refresh attempts with the old cookie are not sent by the browser

### Requirement: View profile
The system SHALL return the authenticated user's profile.

#### Scenario: Get own profile
- **WHEN** an authenticated user sends GET /api/users/me
- **THEN** the system responds 200 with the user's id, email, username, and display name, without the password hash

#### Scenario: Get profile unauthenticated
- **WHEN** a client sends GET /api/users/me without a valid access token
- **THEN** the system responds 401

### Requirement: Update profile
The system SHALL allow an authenticated user to update their display name.

#### Scenario: Successful display name update
- **WHEN** an authenticated user sends PUT /api/users/me with a valid display name
- **THEN** the system updates the display name and responds 200 with the updated profile

#### Scenario: Invalid display name
- **WHEN** an authenticated user sends PUT /api/users/me with a blank display name
- **THEN** the system responds 400 with a fieldErrors entry for "displayName"

### Requirement: Change password
The system SHALL allow an authenticated user to change their password by providing their current password and a new password of at least 8 characters.

#### Scenario: Successful password change
- **WHEN** an authenticated user sends PUT /api/users/me/password with the correct current password and a valid new password
- **THEN** the system stores the new BCrypt hash and responds 200 (or 204)

#### Scenario: Wrong current password
- **WHEN** an authenticated user sends PUT /api/users/me/password with an incorrect current password
- **THEN** the system responds 401 (or 400) and does not change the password

#### Scenario: New password too short
- **WHEN** an authenticated user sends PUT /api/users/me/password with a new password shorter than 8 characters
- **THEN** the system responds 400 with a fieldErrors entry for "newPassword"

### Requirement: Password confidentiality
The system SHALL never expose password values or hashes in any API response, and MUST store passwords only as BCrypt hashes.

#### Scenario: No hash in responses
- **WHEN** any user or auth endpoint returns user data
- **THEN** the response contains no password or password-hash field

### Requirement: Clean Architecture layering for user domain
The user domain and application layers MUST NOT depend on any web or persistence framework, and dependencies MUST point inward through ports.

#### Scenario: User domain independence
- **WHEN** the user domain layer is inspected
- **THEN** it contains no imports from Spring or JPA packages and defines UserRepository as an interface (port)

#### Scenario: User adapter implements port
- **WHEN** the infrastructure layer is inspected
- **THEN** a JPA-backed adapter implements the domain UserRepository port and user interactors depend only on the port

