# ADR-0003: Maven multi-module monorepo organized by clinical module

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

The platform needs several microservices (arrival, triage, consultation) and, later, full clinical modules (inpatient care, obstetrics, primary care). The whole platform should be versioned, built and tested consistently.

## Decision

- A **single repository** with a parent `pom.xml`.
- Top level: **one directory per clinical module** (`emergency/`, later `inpatient/`…) plus `shared-kernel/`.
- Second level: one Maven module per microservice (`emergency/arrival-service`…).
- **Maven** with Maven Wrapper (`./mvnw`).
- `shared-kernel` holds only what is strictly necessary (identifiers, base event types). No clinical logic.
- Clinical modules communicate only through Kafka events, never by importing each other's code.

## Alternatives considered

- **One repository per microservice:** enables independent deployment, but duplicates configuration and complicates cross-cutting changes at this stage.
- **Gradle:** equally valid; Maven is more common in the Spring and healthcare ecosystems and its declarative model is more predictable.
- **Organizing by technical layer (`services/`, `libs/`):** hides the bounded contexts, which are exactly what the structure should expose.

## Consequences

- ✅ `./mvnw verify` builds and tests the whole platform.
- ✅ Adding a module means adding a directory and one line to the parent `pom.xml`.
- ⚠️ Risk of coupling modules for convenience, mitigated by ArchUnit rules and review of `shared-kernel`.

## References

- Eric Evans, *Domain-Driven Design*: bounded contexts and shared kernel.
- Maven: *Multi-module projects* and *dependencyManagement*.
