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
| AI | Spring AI 2.1 with a configurable provider (Claude, Ollama, Amazon Bedrock) |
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

Requirements: Java 21 and Docker (integration tests start Kafka and HAPI FHIR with Testcontainers).

```bash
./mvnw verify            # unit, architecture and integration tests
./mvnw verify -DskipITs  # without integration tests
```

## GitHub Codespaces

The repository includes a dev container (`.devcontainer/devcontainer.json`) with Java 21 and Docker, so the full build, integration tests included, and the local environment run in a codespace. Create one from **Code → Codespaces** on GitHub; a 4-core machine is requested. Then run `./mvnw verify`.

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
| Keycloak (realm `hospital-care`) | http://localhost:8180 |

The `hospital-care` realm has two synthetic users, `admission-clerk` and `triage-nurse`, whose password equals the username. An access token for the arrival API:

```bash
TOKEN=$(curl -s http://localhost:8180/realms/hospital-care/protocol/openid-connect/token \
  -d grant_type=password -d client_id=hospital-care-cli \
  -d username=admission-clerk -d password=admission-clerk | jq -r .access_token)

curl -i -X POST http://localhost:8080/arrivals -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"medicalRecordNumber":"MRN-000123","givenName":"Jane","familyName":"Doe","birthDate":"1980-05-17","chiefComplaint":"Chest pain"}'
```

## AI-assisted triage

`triage-service` starts without AI. The `ollama` profile connects it to a remote model of [Ollama Cloud](https://docs.ollama.com/cloud); it needs an API key and neither Docker nor a local model:

```bash
export OLLAMA_API_KEY=...   # created at https://ollama.com/settings/keys
./mvnw -pl emergency/triage-service -am verify -Dtest=None -Dit.test=OllamaTriageIT \
  -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false   # triages synthetic complaints
```

`OLLAMA_MODEL` and `OLLAMA_BASE_URL` select another model or server.

## Status

Under active development. See the [roadmap](docs/roadmap.md).

> All clinical data is synthetic. This system is not certified for clinical use.
