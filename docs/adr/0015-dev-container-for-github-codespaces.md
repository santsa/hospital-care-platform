# ADR-0015: Dev container for GitHub Codespaces

- **Status:** Proposed
- **Date:** 2026-12-21

## Context

Building the platform needs Java 21, and since [ADR-0014](0014-integration-tests-with-testcontainers.md) `./mvnw verify` also needs Docker for Testcontainers. The local environment ([ADR-0006](0006-local-development-infrastructure.md)) runs Kafka, HAPI FHIR, Kafka UI and Keycloak with Docker Compose. Contributors and reviewers should be able to build, test and run the platform without installing this toolchain on their own machines.

## Decision

The repository includes a dev container definition in `.devcontainer/devcontainer.json`, used by GitHub Codespaces and by any client that supports the Development Containers specification. It is based on the `mcr.microsoft.com/devcontainers/java:3-21-bookworm` image, pinned to Debian 12 because the `docker-in-docker` feature installs Moby packages that are not published for Debian 13 (`trixie`, the default of the `3-21` tag), adds the `docker-in-docker` feature so Testcontainers and Docker Compose work inside the container, requests 4 CPUs and 8 GB of memory, forwards the ports of the arrival service, HAPI FHIR, Kafka UI and Keycloak, and installs the shared modules after creation.

## Alternatives considered

- **Default Codespaces image:** no file to maintain, but the Java version and Docker availability are not guaranteed.
- **Custom Dockerfile:** full control, but more to maintain than an official image with features.
- **Docker outside of Docker (host socket):** lighter, but containers started by tests are siblings on the host, which complicates the addresses Testcontainers reports.
- **Smaller machine (2 CPUs):** cheaper, but HAPI FHIR and Kafka make integration tests slow and close to the memory limit.

## Consequences

- ✅ A codespace runs the full build and the local environment without local setup.
- ✅ The same definition works with dev container support in local editors.
- ⚠️ A 4-core codespace consumes the account's Codespaces quota twice as fast as a 2-core one.
- ⚠️ The first build in a new codespace downloads Maven dependencies and container images.
- ⚠️ If the dev container fails to build, Codespaces starts a recovery container without Java or Docker; the creation log shows the cause.

## References

- Development Containers specification: https://containers.dev/
- GitHub Codespaces, dev container configuration: https://docs.github.com/en/codespaces/setting-up-your-project-for-codespaces/adding-a-dev-container-configuration/introduction-to-dev-containers
- Docker-in-Docker feature: https://github.com/devcontainers/features/tree/main/src/docker-in-docker
- [ADR-0006](0006-local-development-infrastructure.md), [ADR-0014](0014-integration-tests-with-testcontainers.md).
