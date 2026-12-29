# ADR-0018: The triage nurse confirms the discriminators suggested by the AI

- **Status:** Proposed
- **Date:** 2026-12-29

## Context

`triage-service` will use a language model to read the chief complaint and suggest which discriminators of a flowchart the patient presents. The rules in the domain then compute the priority ([ADR-0016](0016-simplified-triage-flowcharts-in-code.md)).

On arrival only a short free-text complaint is known. The model does not see the patient or their vital signs, so it cannot tell that a serious sign is present when nobody has mentioned it, and it can also be wrong about what the text says. A missed sign results in a lower priority and a longer wait.

## Decision

The AI only suggests. A triage nurse (`TRIAGE_NURSE` role) confirms, removes or adds discriminators in every case, and the priority is computed by the domain rules from the confirmed ones. No priority is assigned without that confirmation.

## Alternatives considered

- **The AI alone:** triage is automatic and needs no user interface, but nobody detects a wrong or missing discriminator.
- **The nurse only when the AI is unsure:** less work for the nurse, but a model can be confident and wrong, and those are the cases nobody would review.
- **Retrieval-augmented generation (RAG) to make the AI reliable enough:** it grounds the answers in reference texts, but does not remove errors or add signs that were not reported. The flowcharts also fit in the prompt, so there is nothing to retrieve.

## Consequences

- ✅ A wrong suggestion can be corrected before it affects the patient.
- ✅ Triage does not depend on the AI: without suggestions, the nurse selects the discriminators.
- ⚠️ The service needs an API for the nurse, protected with the `TRIAGE_NURSE` role.
- ⚠️ A nurse may accept suggestions without checking them. The interface must present them as suggestions, not as facts.
- ⚠️ A case stays pending until a nurse handles it, so pending cases must be visible.

## References

- [ADR-0013](0013-jwt-resource-server-with-keycloak.md), [ADR-0016](0016-simplified-triage-flowcharts-in-code.md).
- [Architecture, section 4](../architecture.md#4-fhir-and-ai).
