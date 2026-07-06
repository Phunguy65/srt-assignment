## 1. Dependencies and configuration

- [x] 1.1 Add `spring-boot-starter-security` and `spring-boot-starter-oauth2-resource-server` to `backend/build.gradle` (and matching `-test` starter if available)
- [x] 1.2 Add `jwt.secret`, `jwt.access-ttl`, `jwt.refresh-ttl`, and `todo.cors.allow-credentials` settings to `application.yml` and `application-test.yml`
- [x] 1.3 Add the new JWT/CORS env variables to `.env.example` ← (verify: config keys match what security beans read; test profile has a fixed secret)

## 2. User domain

- [x] 2.1 Create `domain/model/User.java` as a self-validating POJO (id, email, username, displayName, passwordHash) with `create`/`restore` factories and validation (email format, non-blank username/displayName)
- [x] 2.2 Create `domain/exception` types: `UserNotFoundException`, `DuplicateUserException`, `InvalidUserException`, `InvalidCredentialsException`
- [x] 2.3 Create `domain/port/UserRepository.java` with `save`, `findById`, `findByEmailOrUsername`, `existsByEmail`, `existsByUsername` ← (verify: domain package has no Spring/JPA imports; UserRepository is an interface)

## 3. User application layer

- [x] 3.1 Create commands under `application/command`: `RegisterUserCommand`, `AuthenticateUserCommand`, `UpdateProfileCommand`, `ChangePasswordCommand`
- [x] 3.2 Create `RegisterUser` + `RegisterUserInteractor` (hash password via a `PasswordHasher` port, enforce uniqueness, min length 8)
- [x] 3.3 Create `AuthenticateUser` + `AuthenticateUserInteractor` (find by email-or-username, verify password, throw InvalidCredentials on mismatch/unknown)
- [x] 3.4 Create `GetProfile` + interactor and `UpdateProfile` + interactor (update display name)
- [x] 3.5 Create `ChangePassword` + interactor (verify current password, enforce new-password min length, store new hash)
- [x] 3.6 Define a `PasswordHasher` port in the application/domain layer so interactors stay framework-free ← (verify: interactors depend only on ports, no Spring Security imports)

## 4. User persistence

- [x] 4.1 Create `infrastructure/persistence/UserJpaEntity.java` (`users` table; unique constraints on email and username)
- [x] 4.2 Create `UserJpaRepository` (Spring Data) with lookups by email, username, and email-or-username
- [x] 4.3 Create `UserRepositoryAdapter` implementing the domain `UserRepository` port ← (verify: adapter maps entity<->domain both ways, uniqueness checks work)

## 5. Security infrastructure

- [x] 5.1 Create `infrastructure/security/JwtTokenService` to issue access and refresh JWTs (HS256, `sub`=user id, distinct `type` claim, TTLs from config) and validate refresh tokens
- [x] 5.2 Configure a `NimbusJwtDecoder.withSecretKey` bean for the resource server using the shared secret
- [x] 5.3 Create `BCryptPasswordEncoder`-backed `PasswordHasher` adapter bean
- [x] 5.4 Create `SecurityConfig` (`SecurityFilterChain`): permit `/api/auth/register|login|refresh|logout` and actuator health; require auth elsewhere; enable oauth2 resource server (JWT); configure CORS with `allow-credentials`; disable CSRF for the stateless JSON API
- [x] 5.5 Create a current-user resolver that reads the JWT `sub` claim into a UUID for controllers ← (verify: protected endpoints reject missing/expired tokens with 401; public auth endpoints reachable)

## 6. Auth and user web layer

- [x] 6.1 Create request/response DTOs: `RegisterRequest`, `LoginRequest`, `TokenResponse`, `RefreshResponse`, `UpdateProfileRequest`, `ChangePasswordRequest`, `UserResponse` (jakarta validation annotations; no password in responses)
- [x] 6.2 Create `AuthController`: `POST /api/auth/register` (201), `POST /api/auth/login` (200 + set refresh cookie), `POST /api/auth/refresh` (read cookie, 200), `POST /api/auth/logout` (clear cookie)
- [x] 6.3 Create `UserController`: `GET /api/users/me`, `PUT /api/users/me` (display name), `PUT /api/users/me/password`
- [x] 6.4 Implement refresh-token cookie helpers (HttpOnly, SameSite=Strict, Secure-aware, path `/api/auth`)
- [x] 6.5 Extend `GlobalExceptionHandler` for `DuplicateUserException` (409), `InvalidUserException` (400), `InvalidCredentialsException` (401), and `UserNotFoundException` (404) ← (verify: all user-auth spec scenarios return the stated status codes; no password/hash in any response)
- [x] 6.6 Register all new interactors as beans in `UseCaseConfiguration`

## 7. Todo owner scoping

- [x] 7.1 Add `ownerId` (UUID) to `domain/model/Todo` (`create` accepts owner, `restore` carries owner) and expose getter
- [x] 7.2 Update Todo commands (`CreateTodoCommand`, `UpdateTodoCommand`) and use cases to carry/enforce `ownerId`; get/update/delete/toggle must treat non-owned or missing ids as `TodoNotFoundException`
- [x] 7.3 Add `owner_id` column to `TodoJpaEntity`; update `TodoRepositoryAdapter` mapping and add owner-scoped lookups
- [x] 7.4 Update `TodoSpecifications` and `TodoQuery`/repository to filter by owner
- [x] 7.5 Update `TodoController` to resolve the current user id and pass it into commands/queries ← (verify: a user only sees/edits their own Todos; other-owner ids return 404; unauthenticated returns 401)

## 8. Frontend auth

- [x] 8.1 Read `node_modules/next/dist/docs/` relevant guides before writing frontend code
- [x] 8.2 Add auth types to `lib/types.ts` (User/profile, auth requests, TokenResponse)
- [x] 8.3 Extend `lib/api.ts`: `authApi` (register/login/logout/refresh/getProfile/updateProfile/changePassword), keep access token in memory, send `Authorization: Bearer`, use `credentials: 'include'` on auth calls, auto-refresh once on 401 then retry
- [x] 8.4 Create an auth context/provider that restores the session via `/api/auth/refresh` on load and exposes login/logout/user state
- [x] 8.5 Create login and register screens with client-side validation and server-error display
- [x] 8.6 Add a route guard so the Todo view requires authentication; add a logout control
- [x] 8.7 Create a profile screen (view, update display name, change password) ← (verify: unauthenticated users cannot reach the Todo view; session survives reload via refresh; 401 with failed refresh redirects to login)

## 9. Tests and verification

- [x] 9.1 Unit tests for `User` domain validation and `JwtTokenService` (issue/validate access and refresh, expiry, wrong type)
- [x] 9.2 Unit tests for new interactors (register uniqueness + hashing, authenticate success/failure, change password, update profile) with mocked ports
- [x] 9.3 Persistence test: `UserRepositoryAdapterTest` (save, findByEmailOrUsername, uniqueness)
- [x] 9.4 Web tests: `AuthController` and `UserController` covering all user-auth spec scenarios (status codes, cookie set/clear, no password in responses)
- [x] 9.5 Update existing Todo tests (`TodoInteractorsTest`, `TodoControllerTest`, `TodoRepositoryAdapterTest`) for the new `ownerId` signatures and owner scoping, including cross-owner 404 and unauthenticated 401
- [x] 9.6 Run `./gradlew spotlessApply build test` (backend) and `npm run lint && npm run type-check && npm run build` (frontend); fix all failures ← (verify: full backend + frontend build/test pass cleanly)
