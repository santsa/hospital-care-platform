# ADR-0006: Local development infrastructure with Docker Compose

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

From phase 2 onwards, services publish domain events to Kafka and persist clinical data as FHIR R4 resources. Developers need both running locally with a single command, matching the versions the services are tested against.

## Decision

A Compose file at `infrastructure/local/compose.yaml` provides:

| Service | Image | Host endpoint |
|---|---|---|
| Kafka (single-node KRaft) | `apache/kafka:4.4.0` | `localhost:9092` |
| HAPI FHIR R4 server | `hapiproject/hapi:v8.12.0-2` | `http://localhost:8090/fhir` |
| Kafka UI | `kafbat/kafka-ui:v1.5.0` | `http://localhost:8091` |

- **KRaft mode**, no ZooKeeper: ZooKeeper was removed in Kafka 4.x.
- Two listeners: `HOST` (`localhost:9092`) for services running on the developer machine, `INTERNAL` (`kafka:19092`) for containers on the Compose network.
- **Topic auto-creation is disabled.** Topics are part of each service's contract and are declared explicitly, which surfaces naming mistakes early.
- HAPI FHIR uses its default embedded database. Local FHIR data is disposable; it is lost when the container is recreated.
- HAPI allows client-assigned ids and multiple deletes to simplify working with synthetic test data.
- All image tags are pinned; no `latest`.

Automated tests will not depend on this stack: integration tests will use Testcontainers (phase 2).

## Alternatives considered

- **Confluent Platform images:** heavier and with licensing nuances; the official `apache/kafka` image is sufficient.
- **Amazon MSK and AWS HealthLake from the start:** realistic for production, but slow and costly as a development loop. They are evaluated in phase 4.
- **PostgreSQL behind HAPI FHIR:** gives persistent local data, but adds a service with no current need. It can be added later if persistence across restarts becomes useful.
- **Spring Boot Docker Compose support (`spring-boot-docker-compose`):** convenient, but couples service startup to the local stack. It may be adopted per service later.

## Consequences

- ✅ `docker compose -f infrastructure/local/compose.yaml up -d` starts the full local environment.
- ✅ Kafka UI makes topics and events visible while developing.
- ⚠️ The HAPI image is distroless (no shell or `curl`), so it has no container healthcheck. Readiness is checked via `GET /fhir/metadata`.
- ⚠️ Versions must be updated deliberately; Dependabot or Renovate can be introduced later.

## References

- Apache Kafka Docker image: https://hub.docker.com/r/apache/kafka
- HAPI FHIR JPA Server Starter: https://github.com/hapifhir/hapi-fhir-jpaserver-starter
- Kafka UI: https://github.com/kafbat/kafka-ui
