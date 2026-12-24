# ADR-0016: Simplified triage flowcharts defined in code

- **Status:** Proposed
- **Date:** 2026-12-24

## Context

The triage rules ([roadmap](../roadmap.md), phase 3) need concrete presentation flowcharts to evaluate. The official Manchester Triage System flowcharts are published by the Manchester Triage Group in a commercial book, and this is a public repository. No clinician takes part in the project, so its clinical content cannot be validated.

The flowcharts also need a home. They are few, change rarely, and an error in them can assign a lower priority than the patient needs.

## Decision

The platform defines its own simplified flowcharts, starting with chest pain and shortness of breath, as constants in the domain class `FlowchartCatalogue`. They follow the structure of the Manchester method but do not reproduce its official content, and they are not valid for clinical use.

## Alternatives considered

- **Reproducing the official flowcharts:** more realistic, but the content belongs to a third party and publishing it would require confirming its licence terms.
- **YAML or JSON resources:** editable without recompiling, but they need parsing and validation outside the domain, and a mistake appears at startup instead of in a domain test.
- **A database:** allows changes at run time, but adds infrastructure and an administration use case that nothing requires yet.

## Consequences

- ✅ Every sign and its priority is covered by a plain unit test, and a flowchart that omits the life-threatening signs breaks the build.
- ✅ The repository contains no third-party clinical content.
- ⚠️ The signs and priorities are illustrative. A real deployment would need licensed or clinically validated content.
- ⚠️ Changing a flowchart requires a new release. If hospitals need their own flowcharts, the catalogue can move behind an outbound port.
- ⚠️ Presentations outside the catalogue need an explicit rule, to be defined when `PatientArrived` is consumed.

## References

- Manchester Triage Group, *Emergency Triage*, 3rd edition, Wiley.
- [ADR-0002](0002-hexagonal-architecture.md): the domain has the final say on clinical decisions.
- [ADR-0008](0008-domain-model-conventions.md): domain model conventions.
