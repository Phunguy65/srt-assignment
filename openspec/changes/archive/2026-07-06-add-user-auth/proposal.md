## Why

The Todo application currently has no concept of users: every Todo is globally shared and any client can read or mutate any Todo. To support real usage, the system needs authenticated user accounts and per-user Todo ownership so that each person only sees and manages their own Todos.

## What Changes

- Add user registration with email, username, and BCrypt-hashed password (minimum 8 characters).
- Add login accepting either email or username plus password, returning a short-lived access token (JWT, HS256) and a stateless refresh token.
- Add token refresh and logout endpoints. Access token is sent via `Authorization: Bearer`; refresh token is delivered as an HttpOnly `SameSite=Strict` cookie. Logout clears the client cookie (refresh tokens are stateless, not server-revoked).
- Add profile management: view profile, update display name, and change password.
- Protect all Todo endpoints with JWT via OAuth2 Resource Server. **BREAKING**: `/api/todos/**` now requires authentication.
- **BREAKING**: Todos gain an owner. Create assigns the authenticated user as owner; list/get/update/delete/toggle are scoped to the owner. Todos not owned by the caller are treated as not found.
- Add Spring Security and OAuth2 Resource Server dependencies; add JWT and CORS credential configuration.
- Frontend gains login/register screens, an auth context (access token in memory), automatic refresh-on-401, a route guard for the Todo view, logout, and a profile screen.

## Capabilities

### New Capabilities
- `user-auth`: User registration, login (email or username), JWT access/refresh token issuance, token refresh, logout, and profile management (view, update name, change password).
- `auth-web-ui`: Frontend authentication experience — login and register screens, in-memory access token with HttpOnly refresh cookie, auto-refresh on 401, route protection for the Todo view, logout, and profile page.

### Modified Capabilities
- `todo-management`: Todo endpoints now require authentication and are scoped to the owning user. Create assigns owner from the authenticated principal; list/get/update/delete/toggle only operate on the caller's own Todos.
- `todo-web-ui`: Todo screens now operate within an authenticated session and send the access token with every request.

## Impact

- Backend dependencies: add `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server`.
- Backend new code: `domain/model/User`, `domain/port/UserRepository`, user use cases (register, authenticate, refresh, get/update profile, change password), user persistence (JPA entity/repository/adapter), `AuthController`, `UserController`, DTOs, and a `security` package (SecurityConfig, JwtTokenService, PasswordEncoder, current-user resolver).
- Backend modified code: `Todo` domain model, `TodoJpaEntity`, `TodoRepositoryAdapter`, `TodoSpecifications`, all Todo use cases and commands, `TodoController`, `UseCaseConfiguration`, `GlobalExceptionHandler`, `application.yml`, `.env.example`.
- Frontend: `lib/types.ts`, `lib/api.ts`, auth context/provider, login/register/profile screens, route guard, and Todo view integration.
- Configuration: `jwt.secret`, `jwt.access-ttl`, `jwt.refresh-ttl` env variables; CORS `allow-credentials`.
- Tests: user domain/use-case/persistence/web tests, JwtTokenService tests, and updates to existing Todo tests for owner scoping and authentication.
