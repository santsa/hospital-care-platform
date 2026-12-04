# ADR-0009: Framework-free application layer wired through configuration classes

- **Status:** Proposed
- **Date:** 2026-12-04

## Context

Phase 2 introduces the first application service, `RegisterArrivalService`, which implements the `RegisterArrivalUseCase` inbound port. It must be available as a Spring bean so that inbound adapters (REST, Kafka) can use it, and it needs a `java.time.Clock` ([ADR-0008](0008-domain-model-conventions.md)).

Annotating the service with `@Service` is the usual Spring approach, but it couples the application layer to the framework, while the domain is already required to be framework-free ([ADR-0002](0002-hexagonal-architecture.md)).

## Decision

The application layer is plain Java, like the domain, and is enforced by an ArchUnit rule. Application services and shared beans such as the `Clock` are created in `@Configuration` classes in a `config` package, which is the only package allowed to depend on every layer. Adapters may use Spring stereotypes such as `@Component`.

## Alternatives considered

- **Annotate application services with `@Service`:** less code, but the application layer depends on Spring, and its unit tests can no longer prove that it runs without the framework.
- **Declare the beans in the main application class:** keeps one file, but mixes bootstrapping with wiring and grows with every use case.

## Consequences

- ✅ The application layer can be tested and reused without Spring; its unit tests use plain constructors and in-memory fakes.
- ✅ Wiring is explicit and lives in one place per service.
- ✅ `HexagonalArchitectureTest` rejects framework imports in `application`.
- ⚠️ Every new use case needs a bean method in the configuration class.
- ⚠️ New services must copy the updated `HexagonalArchitectureTest`, including the `config` exception.

## References

- Spring Framework, Java-based container configuration: https://docs.spring.io/spring-framework/reference/core/beans/java.html
- ArchUnit, onion architecture: https://www.archunit.org/userguide/html/000_Index.html#_onion_architecture
- [ADR-0002](0002-hexagonal-architecture.md), [ADR-0008](0008-domain-model-conventions.md).
