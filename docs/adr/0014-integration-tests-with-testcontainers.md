# ADR-0014: Integration tests with Testcontainers

- **Status:** Accepted
- **Date:** 2026-12-21

## Context

Unit and slice tests replace HAPI FHIR and Kafka with mocks and in-memory fakes. They cannot detect a transaction the FHIR server rejects, a conditional create that duplicates patients, or an event that never reaches the topic. While writing the first integration test, an approach based on Spring Boot service connections left both adapters inactive without any unit test failing: the adapters are selected with `@ConditionalOnProperty`, which is evaluated before container beans exist. Integration tests must run in every full build, while developers keep a fast cycle without Docker.

## Decision

Each service has integration tests named `<Scenario>IT` in its `integration` test package. They start the full application with `@SpringBootTest` and real infrastructure from Testcontainers, using the same images as `infrastructure/local/compose.yaml`. Containers are static fields shared by the tests of a class, and their addresses are registered with `@DynamicPropertySource` so that property-based adapter selection sees them. Access tokens are simulated with Spring Security's test support. Maven Surefire runs unit tests in the `test` phase and Maven Failsafe runs `*IT` in `integration-test`/`verify`; `-DskipITs` skips them.

## Alternatives considered

- **Shared environment from Docker Compose:** no container start per build, but tests depend on manually started services and on leftover data.
- **Spring Boot service connections (`@ServiceConnection`):** less configuration, but they provide connection details beans instead of properties, so the adapters' activation conditions do not see them.
- **Embedded or in-memory substitutes (embedded Kafka, a mocked FHIR server):** faster, but they do not behave like the real HAPI server or broker version.
- **Keycloak container for real tokens:** covers token validation end to end, at the cost of another slow container; validation rules are already covered by the security tests.

## Consequences

- ✅ The full arrival flow (REST, FHIR transaction, Kafka event) is verified against the versions used locally.
- ✅ Docker images are pinned in one place per environment and kept aligned with the compose file.
- ⚠️ `./mvnw verify` needs Docker and takes about a minute longer for the arrival service.
- ⚠️ Image versions are duplicated between the compose file and the tests and must be updated together.

## References

- Testcontainers for Java: https://java.testcontainers.org/
- Spring Framework, `@DynamicPropertySource`: https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/ctx-management/dynamic-property-sources.html
- Spring Boot, Testcontainers support: https://docs.spring.io/spring-boot/reference/testing/testcontainers.html
- Maven Failsafe Plugin: https://maven.apache.org/surefire/maven-failsafe-plugin/
- [ADR-0006](0006-local-development-infrastructure.md), [ADR-0010](0010-fhir-persistence-of-arrivals.md), [ADR-0011](0011-patient-arrived-event-on-kafka.md).
