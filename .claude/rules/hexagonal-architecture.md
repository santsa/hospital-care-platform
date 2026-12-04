---
paths:
  - "**/src/main/java/**/*.java"
---

# Hexagonal architecture

Every microservice is organized in three layers. Dependencies always point inwards:
`adapter` → `application` → `domain`.

## domain

- Plain Java only. Never import Spring, FHIR (HAPI), Kafka, Jackson, Jakarta or any framework annotation.
- Holds clinical concepts and invariants (e.g. Manchester triage rules, admission criteria).
- Has the final say on any clinical decision.

## application

- `port.in`: one interface per use case (e.g. `RegisterArrivalUseCase`).
- `port.out`: interfaces for what the service needs from outside (persistence, messaging, AI advice).
- `service`: implements `port.in` by orchestrating the domain and `port.out`. Depends only on `domain`.
- Plain Java, like the domain: no Spring annotations. Services are exposed as beans from the `config` package (ADR-0009).

## adapter

- `adapter.in`: REST controllers and Kafka listeners. They translate requests into `port.in` calls and never call `adapter.out` directly.
- `adapter.out`: FHIR clients, Kafka producers and Spring AI clients implementing `port.out`.
- FHIR R4 resources are translated to and from domain objects here. FHIR types never leave the adapter.
- AI is always an outbound adapter. It suggests; the domain validates and decides, and the service must keep working with deterministic rules when the AI is unavailable.

## config

- `@Configuration` classes that create application services and shared beans (e.g. `Clock`). The only package allowed to depend on every layer.

## Modules

- A clinical module (e.g. `inpatient`) never imports code from another module.
- Modules share only `shared-kernel` and event contracts published to Kafka.

These rules are enforced by `HexagonalArchitectureTest` in each service.
