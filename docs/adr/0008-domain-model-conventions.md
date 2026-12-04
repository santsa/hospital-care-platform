# ADR-0008: Domain model conventions for entities and invariants

- **Status:** Proposed
- **Date:** 2026-12-04

## Context

Phase 2 introduces the first domain object, `Patient`, in `arrival-service`. Further entities (`EmergencyEncounter`, triage and admission concepts) will follow in this and other clinical modules. Without a shared convention, each entity could enforce its invariants differently, which makes the domain harder to read and allows invalid objects to be created by bypassing validation.

Constraints:

- The domain is plain Java with no framework dependencies ([ADR-0002](0002-hexagonal-architecture.md)).
- Some invariants depend on the current date (e.g. a birth date cannot be in the future), and tests must be deterministic.
- Patient data is sensitive and must not leak into logs.

## Decision

Domain entities are `final` classes with a private constructor and a static factory method named after the business action (e.g. `Patient.register`), which validates every invariant and throws `IllegalArgumentException` with a descriptive message when one is violated. Entities compare by identity (e.g. the medical record number), rules that depend on the current time receive a `java.time.Clock`, and `toString` exposes only the identifier.

## Alternatives considered

- **Java records with a compact constructor:** concise and immutable, but a record's canonical constructor is always public, so invariants that need extra inputs such as a `Clock` can be bypassed. Records also compare by all fields, which matches value objects rather than entities. Records remain the preferred choice for value objects.
- **Bean Validation annotations (`jakarta.validation`):** declarative, but it adds a framework dependency to the domain and validation only runs when a validator is invoked.
- **Reading the system clock inside the domain (`LocalDate.now()`):** simpler signatures, but tests become dependent on the execution date and the time source is hidden.

## Consequences

- ✅ An invalid entity cannot be constructed anywhere in the system.
- ✅ Time-dependent rules are tested deterministically with `Clock.fixed`; production code passes the system clock from the application layer.
- ✅ A single exception type for invalid input maps directly to a `400 Bad Request` in the REST adapter.
- ✅ Logs that print an entity reveal only its identifier.
- ⚠️ Accessors, `equals`, `hashCode` and `toString` are written by hand and must be kept consistent.
- ⚠️ If the domain later needs to distinguish error categories, a dedicated domain exception may supersede `IllegalArgumentException`.

## References

- `java.time.Clock`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Clock.html
- Java records (JEP 395): https://openjdk.org/jeps/395
- Eric Evans, *Domain-Driven Design*, chapter 5 (Entities and Value Objects).
- [ADR-0002](0002-hexagonal-architecture.md).
