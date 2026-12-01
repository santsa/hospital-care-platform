# ADR-0002: Hexagonal architecture in every microservice

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

Each service combines clinical rules (Manchester triage, admission criteria) with a lot of technology: REST, Kafka, FHIR, LLMs, security and AWS. If clinical rules depend on that technology:

- They are hard to test (a rule test would need Kafka or an LLM).
- Switching providers (Claude → Ollama) requires changing the core.
- New modules cannot reuse the approach without inheriting the dependencies.

## Decision

Use **hexagonal architecture (ports and adapters)** with three layers per service:

1. `domain`: model and rules in plain Java.
2. `application`: use cases and ports (`port.in` / `port.out`).
3. `adapter`: technology-specific port implementations.

Dependencies always point towards the domain, enforced with ArchUnit tests.

## Alternatives considered

- **Classic layered architecture (controller → service → repository):** simpler, but services end up depending on JPA, DTOs and frameworks, and the domain becomes anaemic.
- **Clean Architecture with additional layers:** same idea with more ceremony; no clear benefit at the current size of the system.

## Consequences

- ✅ The domain is tested in milliseconds with plain JUnit, which suits TDD.
- ✅ AI, FHIR and Kafka integrations are interchangeable.
- ✅ The same structure applies to any future module.
- ⚠️ More classes (ports, mappers). An accepted cost of the separation.

## References

- Alistair Cockburn, *Hexagonal Architecture* (2005).
- Tom Hombergs, *Get Your Hands Dirty on Clean Architecture*.
