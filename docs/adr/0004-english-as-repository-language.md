# ADR-0004: English as the repository language

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

The code works alongside FHIR, Spring and Kafka, whose vocabulary is English (`Patient`, `Encounter`, `Observation`). Mixing languages in code (`PacienteEncounterMapper`) is confusing, and the repository is intended for an international audience.

## Decision

All repository content is written in **English**: code, comments, Javadoc, documentation, ADRs, commit messages and PR descriptions.

## Alternatives considered

- **Spanish documentation with English code:** clear for Spanish-speaking readers, but limits the audience and produces a mixed-language repository.
- **Everything in Spanish:** conflicts with FHIR and library vocabulary.

## Consequences

- ✅ Code matches FHIR vocabulary and the wider ecosystem.
- ✅ The repository is accessible to any reviewer.
- ⚠️ Clinical terms specific to the Spanish healthcare system are described in English with their original name where useful.
