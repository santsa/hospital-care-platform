# ADR-0019: Spring AI 2.1 with structured answers for the triage advisor

- **Status:** Accepted
- **Date:** 2026-12-30

## Context

The `TriageAdvisor` port needs an adapter that sends the chief complaint and the flowcharts to a language model and turns the answer into a `TriageSuggestion`. The provider must be replaceable (Claude, Ollama or Amazon Bedrock), and the answer of a model is free text by default, which the domain cannot use.

Two Spring AI lines are maintained: 2.0, built on Spring Boot 4.1, and 2.1, built on Spring Boot 4.2, the version of this platform ([ADR-0005](0005-spring-boot-4-and-archunit.md)).

## Decision

The adapter uses the `ChatClient` of Spring AI 2.1, with versions managed by `spring-ai-bom`. The model answers with a JSON object that contains only names: one flowchart, or none, and its discriminators. The adapter looks those names up in the flowcharts it was given and rejects the whole answer if any of them is unknown.

The flowcharts and the instructions travel in the system message and the chief complaint in the user message. Priorities are not sent.

## Alternatives considered

- **Spring AI 2.0:** also maintained, but built on Spring Boot 4.1; its use with 4.2 is not documented.
- **The SDK of one provider:** fewer layers, but each provider would need its own adapter.
- **Ignoring unknown names and using the rest of the answer:** more tolerant, but the ignored name could stand for the most urgent sign, and the priority would be too low without notice.
- **Asking the model for the priority as well:** contradicts [ADR-0018](0018-simulated-clinical-staff.md).

## Consequences

- ✅ Changing the provider requires configuration, not code.
- ✅ The adapter is tested with a fake `ChatModel`, without network access or cost.
- ✅ Knowing nothing about priorities, the model cannot adapt the discriminators to the priority it would expect.
- ⚠️ Tests with a fake model do not measure how well a real model interprets complaints; that requires an evaluation with synthetic complaints for each provider.
- ⚠️ A complaint is untrusted text and may contain instructions for the model. Separating the messages reduces the risk, and an answer can only select existing names, but it can still select the wrong ones.
- ⚠️ With a cloud provider, the complaint leaves the platform. This is acceptable because all data is synthetic.

## References

- Upgrading to Spring AI 2.1: https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-1.html
- Structured output: https://docs.spring.io/spring-ai/reference/2.1/api/structured-output.html
- [ADR-0016](0016-simplified-triage-flowcharts-in-code.md), [ADR-0018](0018-simulated-clinical-staff.md).
