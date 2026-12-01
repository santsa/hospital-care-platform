# hospital-care-platform

Modular hospital platform built on microservices, hexagonal architecture and HL7 FHIR R4.

The first module models the **hospital emergency department workflow**:

```
Patient arrival → Manchester triage → Consultation (lab results and prior diagnoses) → Admission or discharge decision
```

The platform is designed to grow with new clinical modules (inpatient care, obstetrics, primary care…) without changing existing ones.

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4, Spring Security 7 |
| AI | Spring AI 2.0 with a configurable provider (Claude, Ollama, Amazon Bedrock) |
| Clinical interoperability | HL7 FHIR R4 (HAPI FHIR) |
| Messaging | Apache Kafka |
| Architecture | Hexagonal (ports and adapters), one microservice per workflow stage |
| Methodology | TDD |
| Deployment | AWS |

## Documentation

- [Architecture](docs/architecture.md)
- [Roadmap](docs/roadmap.md)
- [Architecture Decision Records](docs/adr/)

## Build

Requirements: Java 21.

```bash
./mvnw verify
```

## Local environment

Requirements: Docker with Compose v2.

```bash
docker compose -f infrastructure/local/compose.yaml up -d
```

| Service | Endpoint |
|---|---|
| Kafka | `localhost:9092` |
| HAPI FHIR R4 | http://localhost:8090/fhir |
| Kafka UI | http://localhost:8091 |

## Status

Under active development. See the [roadmap](docs/roadmap.md).

> All clinical data is synthetic. This system is not certified for clinical use.
