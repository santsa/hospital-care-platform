# ADR-0020: One Spring profile per AI provider, starting with Ollama

- **Status:** Proposed
- **Date:** 2026-12-30

## Context

`triage-service` must work with Claude, Ollama or Amazon Bedrock ([ADR-0019](0019-spring-ai-for-the-triage-advisor.md)). The build, the tests and a first run of the service cannot depend on an API key, a paid account or a model of several gigabytes. The machines used for development cannot run Docker or a language model either.

Ollama runs models locally or in Ollama Cloud, with the same API. Ollama Cloud requires an API key and does not support structured outputs, that is, it cannot force a model to follow a JSON Schema.

## Decision

Each provider has its own Spring profile (`ollama` first; `claude` and `bedrock` follow) with a configuration file that selects it through `spring.ai.model.chat` and sets its model. Without any of these profiles no provider is active, and the advisor returns no suggestion.

The `ollama` profile calls Ollama Cloud with the model `gemma4:31b`, temperature 0 and no reasoning step. The key comes from the environment variable `OLLAMA_API_KEY`; `OLLAMA_BASE_URL` and `OLLAMA_MODEL` select another server or model.

The request includes a JSON Schema that lists the valid flowchart and discriminator names, plus `None` when no flowchart fits. It is sent as text, so it works with any provider, and the adapter still checks the answer.

## Alternatives considered

- **One provider always active:** simpler configuration, but every start of the service would need it.
- **A property of our own to choose the provider:** duplicates `spring.ai.model.chat`, and the model name and credentials would still have to change with it.
- **A local model in Docker Compose:** free and private, but needs Docker, several gigabytes and a capable machine.
- **Schema enforced by the provider:** prevents unknown names, but Ollama Cloud does not offer it. It can be enabled for the providers that do.

## Consequences

- ✅ The service starts and is tested without AI, network or credentials.
- ✅ Nothing is installed or downloaded to use a model.
- ✅ An optional integration test, `OllamaTriageIT`, triages synthetic complaints with the real model when `OLLAMA_API_KEY` is set.
- ⚠️ Complaints are sent to Ollama Cloud, and each request consumes the usage or credits of the account. Only synthetic data may be used.
- ⚠️ Without an enforced schema, a model may return unknown names or extra text, and that answer is rejected. In trials, `llama3.2:3b` invented names and `qwen3:4b` added its reasoning, while the small `gemma4:e2b` always returned valid answers.
- ⚠️ Valid answers can still be wrong. The trials used fewer than ten complaints; a larger evaluation is needed.
- ⚠️ Temperature 0 makes answers more repeatable, but does not guarantee identical ones.

## References

- Ollama Cloud: https://docs.ollama.com/cloud
- Structured outputs in Ollama: https://docs.ollama.com/capabilities/structured-outputs
- Ollama in Spring AI: https://docs.spring.io/spring-ai/reference/2.1/api/chat/ollama-chat.html
