# CLAUDE.md

Guidelines for AI assistants and contributors working in this repository.

## Project

A modular hospital platform built on microservices. The first module is the emergency department (`emergency`). Start with `docs/architecture.md` and `docs/roadmap.md`.

## Workflow

- **Small increments.** Each PR addresses a single concern and can be reviewed in a few minutes.
- **Record decisions.** Every architectural, library or convention decision is recorded as an ADR in `docs/adr/` (see `0000-template.md`). The PR links its ADR.
- **Strict TDD in the domain.** Red → green → refactor. Tests are written before production code.
- **Follow the roadmap.** Work belonging to a later phase is noted in the roadmap, not implemented early.

## Architecture rules (non-negotiable)

- Hexagonal architecture in every microservice: `domain` → `application` → `adapter`.
- `domain` is plain Java: **no** Spring, FHIR, Kafka, Jackson or framework annotations.
- `application` defines ports (`port.in`, `port.out`) and use cases. It depends only on `domain`.
- `adapter` implements ports (REST, Kafka, FHIR, AI, persistence). It is the only place where technology appears.
- AI (Spring AI) is **always an outbound adapter**. It never makes clinical decisions on its own: the domain validates and has the final say.
- FHIR R4 is the external exchange format, not the domain model. Translation happens in adapters.
- A clinical module (e.g. `inpatient`) must not depend on another module's code. Modules share only `shared-kernel` and events published to Kafka.
- These rules are enforced with ArchUnit tests.

## Conventions

- **English everywhere in the repository:** code, comments, Javadoc, documentation, ADRs, commit messages and PR descriptions.
- Professional tone in all repository content.
- Root package: `com.hospitalcare.<module>.<service>`.
- Commits follow [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `test:`, `docs:`, `refactor:`, `chore:`).
- Patient data is always synthetic.

## Commands

Requirements: Java 21. Maven is not required; use the wrapper.

```bash
./mvnw verify                                    # build and run all tests, including ArchUnit rules
./mvnw -pl emergency/arrival-service -am verify  # a single service and its dependencies
./mvnw -pl emergency/arrival-service spring-boot:run

docker compose -f infrastructure/local/compose.yaml up -d     # Kafka, HAPI FHIR R4, Kafka UI
docker compose -f infrastructure/local/compose.yaml down -v   # stop and discard local data
```

Every new service ships its own `HexagonalArchitectureTest` with the base package adjusted.
