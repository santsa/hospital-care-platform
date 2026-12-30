# CLAUDE.md

Guidelines for AI assistants and contributors working in this repository.

## Project

A modular hospital platform built on microservices. The first module is the emergency department (`emergency`). Start with `docs/architecture.md` and `docs/roadmap.md`.

## Workflow

- **Small increments.** Each PR addresses a single concern and can be reviewed in a few minutes.
- **Record decisions.** Every architectural, library or convention decision is recorded as an ADR in `docs/adr/`. The PR links its ADR.
- **Strict TDD in the domain.** Red → green → refactor. Tests are written before production code.
- **Follow the roadmap.** Work belonging to a later phase is noted in the roadmap, not implemented early.

## Rules and skills

Detailed guidelines live in `.claude/rules/` (see ADR-0007):

- `hexagonal-architecture.md`: layers, ports, adapters, FHIR and AI placement, module isolation.
- `testing-tdd.md`: TDD cycle, test types per layer, test naming.
- `conventions.md`: language, naming, commits, pull requests, data.

Recurring tasks live in `.claude/skills/`:

- `new-adr`: record a decision as a new ADR.
- `new-clinical-module`: scaffold a clinical module or a service with the hexagonal layout.

## Commands

Requirements: Java 21 and Docker (integration tests use Testcontainers). Maven is not required; use the wrapper.

```bash
./mvnw verify                                    # build and run all tests, including ArchUnit rules and *IT
./mvnw verify -DskipITs                          # unit tests only, without Docker
./mvnw -pl emergency/arrival-service -am verify  # a single service and its dependencies
./mvnw install -DskipTests                       # install shared modules once before running a service
./mvnw -pl emergency/arrival-service spring-boot:run   # in-memory store
./mvnw -pl emergency/arrival-service spring-boot:run -Dspring-boot.run.profiles=local   # HAPI FHIR and Kafka from compose
./mvnw -pl emergency/triage-service spring-boot:run -Dspring-boot.run.profiles=local    # Kafka from compose
./mvnw -pl emergency/triage-service spring-boot:run -Dspring-boot.run.profiles=local,ollama   # also a remote model; needs OLLAMA_API_KEY

docker compose -f infrastructure/local/compose.yaml up -d     # Kafka, HAPI FHIR R4, Kafka UI, Keycloak
docker compose -f infrastructure/local/compose.yaml down -v   # stop and discard local data
```

Every new service ships its own `HexagonalArchitectureTest` with the base package adjusted.
