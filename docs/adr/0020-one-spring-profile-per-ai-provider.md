# ADR-0020: One Spring profile per AI provider, starting with Ollama

- **Status:** Proposed
- **Date:** 2026-12-30

## Context

`triage-service` must work with Claude, Ollama or Amazon Bedrock ([ADR-0019](0019-spring-ai-for-the-triage-advisor.md)). The build, the tests and a first run of the service cannot depend on an API key, a paid account or a model of several gigabytes.

## Decision

Each provider has its own Spring profile (`ollama` first; `claude` and `bedrock` follow) with a configuration file that selects it through `spring.ai.model.chat` and sets its model. Without any of these profiles no provider is active, and the advisor returns no suggestion.

The `ollama` profile uses the model `llama3.2:3b` with temperature 0.

## Alternatives considered

- **One provider always active:** simpler configuration, but every start of the service would need it.
- **A property of our own to choose the provider:** duplicates `spring.ai.model.chat`, and the model name and credentials would still have to change with it.
- **Claude first:** probably better answers, but it needs a paid API key from the first run.
- **A larger or reasoning local model:** may interpret complaints better, but is slower without a GPU, and Spring AI warns that reasoning models may return text instead of JSON.

## Consequences

- ✅ The service starts and is tested without AI, network or credentials.
- ✅ With Ollama, complaints stay on the machine and there is no cost per request.
- ✅ `llama3.2:3b` takes 2 GB and officially supports Spanish and English.
- ⚠️ A small model makes more mistakes, so the quality of its choices has to be measured with synthetic complaints.
- ⚠️ Temperature 0 makes answers more repeatable, but does not guarantee identical ones.
- ⚠️ The libraries of every provider are packaged with the service, although only one is used.

## References

- Ollama in Spring AI: https://docs.spring.io/spring-ai/reference/2.1/api/chat/ollama-chat.html
- Structured output by provider: https://docs.spring.io/spring-ai/reference/structured-output/native.html
- Llama 3.2: https://ollama.com/library/llama3.2
