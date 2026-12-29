# ADR-0018: The AI plays the clinical staff, without human confirmation

- **Status:** Proposed
- **Date:** 2026-12-29

## Context

The platform demonstrates a complete hospital circuit with synthetic patients: arrival, triage, consultation and decision. `triage-service` will use a language model to read the chief complaint and suggest which discriminators of a flowchart the patient presents; the domain rules then compute the priority ([ADR-0016](0016-simplified-triage-flowcharts-in-code.md)). Somebody has to accept those suggestions.

Waiting for a person in each step would stop the circuit and require a user interface for every role. On the other hand, the model only knows a short free-text complaint: it can be wrong, and it cannot report a serious sign that nobody has mentioned.

## Decision

The AI plays the triage nurse and, in later phases, the physician. Its discriminators are accepted without human confirmation, so the circuit runs from end to end on its own.

The AI never sets the priority. It can only choose discriminators that belong to a flowchart, and the domain rules compute the priority from them. When no discriminator can be obtained (the AI is unavailable, no flowchart fits or none of its signs is recognized), the case receives the default priority `URGENT`, never a lower one.

## Alternatives considered

- **A nurse confirms every suggestion:** the appropriate choice for real patients, but it stops the circuit at each step and needs an interface that is not the purpose of the project.
- **A nurse confirms only when the AI is unsure:** has the same cost, and a model can be confident and wrong.
- **The AI sets the priority directly:** simpler, but the result could not be explained or tested, and the flowcharts would have no use.

## Consequences

- ✅ The whole circuit can be run and tested without manual steps.
- ✅ Each priority can be traced to a discriminator of a flowchart.
- ⚠️ Nobody corrects a wrong suggestion, and a missed sign can lower the priority. This is acceptable only because every patient is synthetic; use with real patients would require human confirmation and a new ADR.
- ⚠️ The default priority hides an AI outage behind plausible results, so the cases that receive it must be identifiable.

## References

- [ADR-0008](0008-domain-model-conventions.md), [ADR-0016](0016-simplified-triage-flowcharts-in-code.md).
- [Architecture, section 4](../architecture.md#4-fhir-and-ai).
