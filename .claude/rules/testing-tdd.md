---
paths:
  - "**/src/main/java/**/domain/**/*.java"
  - "**/src/main/java/**/application/**/*.java"
  - "**/src/test/java/**/*.java"
---

# Test-driven development

## Cycle

Domain and application code is written test-first: red → green → refactor.

1. **Red:** write one failing test that describes a single behaviour. Run it and confirm it fails for the expected reason.
2. **Green:** write the minimum production code that makes it pass.
3. **Refactor:** improve names and structure with all tests green.

Never write domain or application code that no failing test asked for.

## Test types by layer

| Layer | Test type | Tools |
|---|---|---|
| `domain` | Plain unit tests, no Spring context | JUnit 5, AssertJ |
| `application` | Unit tests with outbound ports replaced by in-memory fakes or mocks | JUnit 5, AssertJ, Mockito |
| `adapter` | Slice or integration tests | Spring Boot test slices, Testcontainers |
| Architecture | Layer and dependency rules | ArchUnit (`HexagonalArchitectureTest`) |

## Conventions

- Test class name: `<ClassUnderTest>Test`, in the same package as the class under test.
- Integration tests that need real infrastructure (Testcontainers) are named `<Scenario>IT`, live in the service's `integration` test package and run with Failsafe (ADR-0014).
- Test method names describe behaviour in snake_case, e.g. `rejects_arrival_without_timestamp`.
- One behaviour per test; arrange, act and assert are visually separated.
- Test data is always synthetic. Never use real patient data.
- AI adapters are never called from unit tests; use a fake `port.out` implementation.

## Commands

```bash
./mvnw -pl emergency/arrival-service -am verify   # one service and its dependencies
./mvnw verify                                     # everything, including ArchUnit rules and *IT (Docker required)
./mvnw verify -DskipITs                           # unit tests only, without Docker
```
