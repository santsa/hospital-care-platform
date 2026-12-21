# ADR-0013: JWT resource server with Keycloak

- **Status:** Proposed
- **Date:** 2026-12-21

## Context

`POST /arrivals` registers patient data and must only be used by admission staff. The services are stateless APIs called by other applications, so they should not manage users or passwords themselves. Later services (triage, consultation) need the same mechanism with their own roles, and developers need real tokens to exercise the API locally.

## Decision

Each service is an OAuth 2.0 resource server (`spring-boot-starter-security-oauth2-resource-server`) that accepts JWT bearer tokens from the issuer in `spring.security.oauth2.resourceserver.jwt.issuer-uri` (environment variable `HOSPITALCARE_ISSUER_URI`). Roles come from a top-level `roles` claim and become `ROLE_<name>` authorities. The arrival service allows `POST /arrivals` to `ADMISSION_CLERK` and denies every other request. Sessions and CSRF protection are disabled because no cookies are used. Locally, Keycloak runs in Docker Compose and imports the synthetic realm `hospital-care` with the roles `ADMISSION_CLERK` and `TRIAGE_NURSE`, one user per role and a public client with direct access grants for command-line use.

## Alternatives considered

- **Symmetric key shared with the services:** no identity provider to run, but every service could forge tokens and keys must be rotated by hand.
- **Spring Authorization Server as a platform service:** fully in Java, but it is code to build and maintain for a concern that standard products cover.
- **Keycloak's nested `realm_access.roles` claim:** available without a mapper, but ties the services to Keycloak's token layout; a flat `roles` claim is easy to produce with any provider.
- **Validation only, without a local issuer:** less infrastructure, but the API cannot be called locally with real tokens.

## Consequences

- ✅ Services only validate signatures against the issuer's published keys and never see passwords.
- ✅ New services reuse the realm by adding roles; the provider can be replaced by any OpenID Connect issuer that emits a `roles` claim.
- ✅ Controller tests use Spring Security's `jwt()` support and need no running identity provider.
- ⚠️ The local realm uses the password grant and well-known credentials; they are for synthetic local development only, and real deployments use the authorization code or client credentials flows.
- ⚠️ The issuer must be reachable when the first request is validated; Testcontainers coverage follows in phase 2, item 7.

## References

- Spring Security, OAuth 2.0 resource server JWT: https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
- Keycloak, importing a realm at startup: https://www.keycloak.org/server/importExport
- Keycloak container guide: https://www.keycloak.org/server/containers
- RFC 6750, bearer token usage: https://www.rfc-editor.org/rfc/rfc6750
- [ADR-0006](0006-local-development-infrastructure.md).
