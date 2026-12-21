# ADR-0012: Hospital as encounter service provider

- **Status:** Accepted
- **Date:** 2026-12-16

## Context

Encounters stored on FHIR ([ADR-0010](0010-fhir-persistence-of-arrivals.md)) do not say which hospital provides them. The platform is meant to be deployed for more than one hospital, and downstream services (triage, admission, reporting) need to tell their encounters apart. FHIR R4 records this as `Encounter.serviceProvider`, a reference to an `Organization`. The hospital is a property of the deployment, not of each arrival, and the FHIR server rejects references to resources that do not exist.

## Decision

Each deployment configures its hospital with `hospitalcare.fhir.organization.identifier` and `hospitalcare.fhir.organization.name`; `application.yml` provides a synthetic default. The FHIR adapter adds the hospital to the arrival transaction as an active `Organization`, created only if none has the same identifier (`ifNoneExist=identifier=https://hospitalcare.example/fhir/sid/organization|<code>`), and the encounter references it through its temporary `urn:uuid` full URL. The hospital is not part of the domain model or the REST request.

## Alternatives considered

- **Configured logical id (`Organization/<id>`):** a smaller transaction, but the organization must be loaded on every FHIR server beforehand and ids differ between servers.
- **Hospital in the arrival request:** lets one instance serve several hospitals, but clients could register arrivals for a hospital they do not belong to.
- **Hospital in the domain model:** not needed by any current domain rule; it can move there when a rule depends on it.
- **`Encounter.location` and `Encounter.participant` now:** the treatment area and the professionals are assigned during triage and consultation, so they are left to those phases.

## Consequences

- ✅ Every encounter states its hospital, and the service needs no data loaded beforehand on the FHIR server.
- ✅ Repeated arrivals reuse the same `Organization`.
- ⚠️ Each transaction carries the conditional `Organization` entry, an extra search on the server per arrival.
- ⚠️ Changing the configured name does not update an existing `Organization`; hospital master data belongs to a future administration module.

## References

- FHIR R4 Encounter.serviceProvider: https://hl7.org/fhir/R4/encounter-definitions.html#Encounter.serviceProvider
- FHIR R4 Organization: https://hl7.org/fhir/R4/organization.html
- FHIR R4 conditional create: https://hl7.org/fhir/R4/http.html#ccreate
- [ADR-0010](0010-fhir-persistence-of-arrivals.md).
