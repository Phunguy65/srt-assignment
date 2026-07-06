## Context

The backend follows a hexagonal architecture: framework-agnostic `domain` (POJOs with self-validation, ports), `application` (use-case interfaces + interactors, commands), and `infrastructure` (JPA persistence, web controllers/DTOs, Spring configuration). Todos are currently unauthenticated and globally shared. The frontend is a Next.js 16 / React 19 / Ant Design 6 SPA that calls the backend directly via `lib/api.ts`.

This change introduces authenticated users and scopes Todos to their owner. The project has no real Todo data yet, so the Todo model can be modified directly without data migration.

## Goals / Non-Goals

**Goals:**
- Users register (email + username + password), log in with email or username, and manage their profile.
- Issue JWT access tokens (HS256) validated via Spring's OAuth2 Resource Server.
- Deliver refresh tokens as HttpOnly `SameSite=Strict` cookies; support token refresh and logout.
- Scope all Todo operations to the authenticated owner.
- Preserve the existing hexagonal structure and code style (self-validating domain POJOs, interface + interactor use cases, separate JPA entities).

**Non-Goals:**
- Role-based authorization (ADMIN/USER) or an admin user-management UI.
- Email verification, password reset / forgot-password flows.
- Server-side refresh token revocation or rotation (refresh tokens are stateless).
- OAuth2 Authorization Server / Authorization Code flow (first-party login only).
- Third-party / social login.

## Decisions

### Custom login endpoint + self-signed JWT, validated by Resource Server
`POST /api/auth/login` verifies BCrypt credentials and issues a JWT signed with HMAC HS256. Todo and profile endpoints are protected by `spring-boot-starter-oauth2-resource-server` configured with the same symmetric secret.
- **Why**: OAuth 2.1 (Spring Authorization Server) removed the Resource Owner Password grant, so a SPA username/password form cannot use the Authorization Server without redirect-based Authorization Code flow. A custom endpoint keeps the SPA login simple while still using standard JWT + resource-server validation.
- **Alternatives**: Full Spring Authorization Server (rejected: overkill and awkward for first-party SPA login); session cookies (rejected: user chose stateless JWT).

### HMAC HS256 with a shared secret
Both signing (JwtTokenService) and verification (resource server `NimbusJwtDecoder.withSecretKey`) use a secret from `jwt.secret` env var.
- **Why**: Simpler than RSA key management for a single-service deployment; symmetric key is sufficient because the same service signs and verifies.
- **Alternatives**: RSA in-memory (tokens die on restart), RSA from file/env (extra key management). Both rejected for simplicity.

### Split token storage
Access token (short TTL, e.g. 15 min) returned in the login/refresh response body; frontend keeps it in memory only. Refresh token (longer TTL, e.g. 7 days) set as an HttpOnly `SameSite=Strict` cookie scoped to `/api/auth`.
- **Why**: Keeping the access token out of `localStorage` reduces XSS token theft; HttpOnly refresh cookie is not readable by JS. Short refresh TTL limits exposure given stateless (non-revocable) tokens.
- **Trade-off**: Access token in memory is lost on full page reload; the app must call `/api/auth/refresh` on load to restore the session from the cookie.

### Stateless refresh tokens
Refresh tokens are self-contained JWTs (distinct `type` claim) not stored server-side. `/api/auth/refresh` validates the refresh JWT from the cookie and issues a new access token. `/api/auth/logout` clears the cookie.
- **Why**: User explicitly chose stateless for simplicity.
- **Trade-off**: Logout only clears the client cookie; a copied refresh token remains valid until expiry. Mitigated by short refresh TTL.

### Login by email OR username
Registration requires a unique email and unique username. Login accepts a single `identifier` field matched against both.
- **Why**: User requested both. Repository exposes `findByEmailOrUsername`.

### Todo ownership via `ownerId`
`Todo` domain gains an `ownerId` (UUID). `create` assigns the authenticated user; `list/get/update/delete/toggle` filter by owner. Operations on Todos not owned by the caller return `TodoNotFoundException` (404) to avoid leaking existence.
- **Why**: Simplest ownership model; 404 (not 403) prevents enumeration.

### Current-user resolution from JWT `sub`
JWT `sub` claim carries the user id (UUID). A resolver reads the authenticated principal and provides the owner id to controllers, which pass it into commands/use cases.
- **Why**: Keeps domain/application free of Spring Security types; the web layer translates the principal into a plain UUID.

## Risks / Trade-offs

- [Stateless logout does not revoke tokens] → Keep refresh TTL short (7 days); document the limitation.
- [Shared HS256 secret leakage compromises all tokens] → Load secret from env, never commit; document rotation requires redeploy (invalidates existing tokens).
- [Modifying Todo use cases and their tests is broad] → No real data exists; update Todo domain/entity/use cases/tests together and rely on the existing test suite plus new owner-scoping tests.
- [Access token lost on page reload] → On app load, attempt silent `/api/auth/refresh` using the cookie before deciding auth state.
- [CORS with credentials] → Configure `allow-credentials: true` with an explicit allowed origin (no wildcard); frontend uses `credentials: 'include'` on auth requests.
- [Next.js 16 breaking changes] → Read `node_modules/next/dist/docs/` before writing frontend code.

## Migration Plan

No data migration required (no real Todo data). `ddl-auto: update` adds the `users` table and the `owner_id` column on `todos` automatically. Deployment requires setting `jwt.secret`, `jwt.access-ttl`, and `jwt.refresh-ttl` env variables. Rollback: revert code; the added table/column are additive and can remain.

## Open Questions

None — all decisions confirmed in conversation.
