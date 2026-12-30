# ADR-0020: One Spring profile per AI provider, starting with Ollama

- **Status:** Proposed
- **Date:** 2026-12-30

## Context

`triage-service` must work with Claude, Ollama or Amazon Bedrock ([ADR-0019](0019-spring-ai-for-the-triage-advisor.md)). The build, the tests and a first run of the service cannot depend on an API key, a paid account or a model of several gigabytes.

## Decision

Each provider has its own Spring profile (`ollama` first; `claude` and `bedrock` follow) with a configuration file that selects it through `spring.ai.model.chat` and sets its model. Without any of these profiles no provider is active, and the advisor returns no suggestion.

The `ollama` profile uses the model `qwen3:4b` with temperature 0 and without its reasoning step.

The adapter sends a JSON Schema that lists the valid flowchart and discriminator names, plus `None` when no flowchart fits, and asks the provider to enforce it. Providers without structured output receive the schema as instructions.

## Alternatives considered

- **One provider always active:** simpler configuration, but every start of the service would need it.
- **A property of our own to choose the provider:** duplicates `spring.ai.model.chat`, and the model name and credentials would still have to change with it.
- **Claude first:** probably better answers, but it needs a paid API key from the first run.
- **`llama3.2:3b`:** smaller (2 GB), but in a trial with seven synthetic complaints it added signs that were not stated, such as signs of shock for a severe chest pain, while `qwen3:4b` failed in one.
- **Asking for the valid names only in the prompt:** in the same trial, `llama3.2:3b` returned names outside the flowcharts in five of the seven answers, which the adapter has to reject.

## Consequences

- ✅ The service starts and is tested without AI, network or credentials.
- ✅ With Ollama, complaints stay on the machine and there is no cost per request.
- ✅ With the schema enforced, every answer uses existing names.
- ✅ `qwen3:4b` takes 2.5 GB and answered in about five seconds on four CPU cores, for complaints in English and Spanish.
- ⚠️ A small model makes mistakes: for a cough with fever and shortness of breath, `qwen3:4b` selected almost every sign, which raises the priority to `IMMEDIATE`. Seven complaints are only a first check; a larger evaluation is needed.
- ⚠️ Temperature 0 makes answers more repeatable, but does not guarantee identical ones.
- ⚠️ The libraries of every provider are packaged with the service, although only one is used.

## References

- Ollama in Spring AI: https://docs.spring.io/spring-ai/reference/2.1/api/chat/ollama-chat.html
- Structured output by provider: https://docs.spring.io/spring-ai/reference/structured-output/native.html
- Qwen 3: https://ollama.com/library/qwen3
