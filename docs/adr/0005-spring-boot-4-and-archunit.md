# ADR-0005: Spring Boot 4.2 as the base and ArchUnit to enforce the architecture

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

We need a skeleton that builds from day one and a way to guarantee that the rules in [ADR-0002](0002-hexagonal-architecture.md) hold without relying on anyone's memory. A rule that exists only in a document eventually gets broken.

## Decision

- The parent POM inherits from `spring-boot-starter-parent` **4.2.0** (latest stable release at the time of writing), so Spring, Jackson, JUnit, Mockito and the rest share compatible versions.
- **Maven Wrapper** (`./mvnw`, Maven 3.9.11): the same Maven version for everyone, with nothing to install.
- **ArchUnit** (1.5.1) with three rules per service, run as regular tests:
  1. Dependencies point inwards (`onionArchitecture`).
  2. The domain does not depend on Spring, FHIR, Kafka, Jackson or Jakarta.
  3. Inbound adapters do not use outbound adapters.
- Rules use `allowEmptyShould(true)` because the packages are still empty; they take effect as soon as code is added.
- The service starts with `spring-boot-starter` only. Web, Kafka, FHIR and Security are added in phase 2, each when a test requires it.

## Alternatives considered

- **Managing versions with a custom BOM:** more control, more maintenance, no clear benefit while Spring Boot covers the dependencies.
- **Manual architecture review in PRs:** does not scale and fails silently.
- **Separate Maven modules per layer (`arrival-domain`, `arrival-adapter`…):** the compiler would prevent forbidden dependencies, but triples the number of `pom.xml` files from the start. Can be adopted later through a new ADR if the project grows.

## Consequences

- ✅ `./mvnw verify` fails if Spring leaks into the domain. Verified: a `@Component` class in `domain` breaks the build with an explicit message.
- ✅ Each new service copies `HexagonalArchitectureTest` and is protected immediately.
- ⚠️ Rules are duplicated per service; they will be extracted into a shared test module once a second service exists.

## References

- https://www.archunit.org/userguide/html/000_Index.html (*Architectures* section).
- Spring Boot 4: dependency management and `spring-boot-starter-parent`.
