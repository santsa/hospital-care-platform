# ADR-0010: FHIR persistence of arrivals

- **Status:** Accepted
- **Date:** 2026-12-07

## Context

Phase 2 stores each registered arrival on the HAPI FHIR R4 server provided by the local infrastructure ([ADR-0006](0006-local-development-infrastructure.md)). An arrival creates a `Patient`, who may already exist from an earlier visit, and an `Encounter` that references that patient. The domain identifiers (medical record number and `EncounterId`) must be recognisable on the FHIR server, and a failed write must not leave a patient without its encounter.

## Decision

The FHIR adapter sends one transaction `Bundle` per arrival. The `Patient` entry uses a conditional create (`ifNoneExist=identifier=<system>|<mrn>`) and a temporary `urn:uuid` full URL that the `Encounter` entry references. Identifiers use the systems `https://hospitalcare.example/fhir/sid/mrn` and `https://hospitalcare.example/fhir/sid/encounter-id`. The encounter is created with status `arrived`, class `EMER` (HL7 v3 ActCode), the arrival time as `period.start` and the chief complaint as `reasonCode.text`. The adapter is active when `hospitalcare.fhir.base-url` is set; otherwise an in-memory store is used.

## Alternatives considered

- **Separate requests for patient and encounter:** simpler requests, but needs an extra read of the server-assigned patient id and can leave a patient without an encounter if the second request fails.
- **Client-assigned resource ids (`PUT Patient/<mrn>`):** avoids the conditional create, but exposes the medical record number in resource URLs and depends on the server allowing client ids.
- **Coding the chief complaint with SNOMED CT now:** more interoperable, but requires a terminology service and a triage-level vocabulary that belongs to phase 3.

## Consequences

- ✅ Each arrival is stored atomically, and returning patients are not duplicated.
- ✅ Domain identifiers can be searched on the FHIR server by their system.
- ✅ The service still runs without a FHIR server, using the in-memory store.
- ⚠️ `hospitalcare.example` identifier systems are placeholders for synthetic data; a real deployment uses the hospital's own systems.
- ⚠️ The HAPI client call is not covered by unit tests; it is verified against a real server with Testcontainers in phase 2, item 7.

## References

- FHIR R4 transactions: https://hl7.org/fhir/R4/http.html#transaction
- FHIR R4 conditional create: https://hl7.org/fhir/R4/http.html#ccreate
- FHIR R4 Encounter: https://hl7.org/fhir/R4/encounter.html
- HAPI FHIR generic client: https://hapifhir.io/hapi-fhir/docs/client/generic_client.html
- [ADR-0006](0006-local-development-infrastructure.md), [ADR-0008](0008-domain-model-conventions.md).
