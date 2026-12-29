# Architecture

This document describes **how the platform is organized and why**. Individual decisions are recorded in the [ADRs](adr/).

## 1. Overview

The platform is split into **clinical modules** (bounded contexts, in DDD terms). Each module contains one or more **microservices**, and each microservice follows a **hexagonal architecture**.

```
hospital-care-platform/
├── pom.xml                    Parent POM (Spring Boot 4.2, shared versions)
├── shared-kernel/             Minimal types shared by all modules
├── emergency/                 Emergency department module (first module)
│   ├── arrival-service/       Patient arrival and registration
│   ├── triage-service/        Manchester triage (AI-assisted, phase 3 in progress)
│   └── (consultation-service/) Phase 4: consultation, prior results, admission decision
├── (outpatient/)              Future: outpatient consultations
├── (inpatient/)               Future: inpatient care
├── (obstetrics/)              Future: obstetrics
├── (primary-care/)            Future: primary care
├── infrastructure/            Local docker-compose, AWS infrastructure as code
└── docs/                      Documentation and ADRs
```

## 2. Emergency department workflow

```mermaid
sequenceDiagram
    actor P as Patient
    participant A as arrival-service
    participant K as Kafka
    participant T as triage-service
    participant C as consultation-service
    participant F as FHIR R4 server
    participant AI as LLM (Claude / Ollama / Bedrock)

    P->>A: Arrives at the ED (POST /arrivals)
    A->>F: Create/update Patient and Encounter
    A->>K: PatientArrived
    K->>T: PatientArrived
    T->>AI: Discriminator suggestion (optional)
    T->>T: Manchester rules (domain decides)
    T->>K: PatientTriaged (priority 1-5)
    K->>C: PatientTriaged
    C->>F: Read Observation (lab results) and Condition (prior diagnoses)
    C->>C: Decision: admit / discharge / observation
    C->>K: AdmissionDecided
```

Every arrow into Kafka is a published **domain event**. Services never call each other directly, so a future module (e.g. inpatient care) can consume `AdmissionDecided` without the emergency module knowing it exists.

### Manchester triage levels

| Level | Colour | Name | Maximum waiting time |
|---|---|---|---|
| 1 | 🔴 Red | Immediate | 0 min |
| 2 | 🟠 Orange | Very urgent | 10 min |
| 3 | 🟡 Yellow | Urgent | 60 min |
| 4 | 🟢 Green | Standard | 120 min |
| 5 | 🔵 Blue | Non-urgent | 240 min |

The Manchester Triage System selects a **presentation flowchart** (e.g. "chest pain") and evaluates its **discriminators** (e.g. "severe pain", "airway compromise") from most to least severe. The first one that applies sets the priority. The flowcharts in this repository are simplified examples, not the official ones ([ADR-0016](adr/0016-simplified-triage-flowcharts-in-code.md)).

## 3. Hexagonal architecture inside each microservice

```
com.hospitalcare.emergency.triage
├── domain/            Model and business rules. Plain Java.
├── application/
│   ├── port/in/       Use cases offered by the service (interfaces)
│   ├── port/out/      What the service needs from the outside (interfaces)
│   └── service/       Use case implementations
└── adapter/
    ├── in/web/        REST controllers
    ├── in/messaging/  Kafka consumers
    ├── out/fhir/      FHIR R4 client
    ├── out/messaging/ Kafka producers
    └── out/ai/        Spring AI
```

**Dependency rule:** dependencies always point inwards.

```
adapter ──▶ application ──▶ domain
```

- The **domain** has no knowledge of Spring, Kafka or FHIR. It is tested with plain JUnit and runs in milliseconds.
- The **application** layer orchestrates: it receives a request through an inbound port, uses the domain and talks to the outside world through outbound ports.
- **Adapters** are interchangeable. Replacing Claude with Ollama, or Kafka with another broker, means writing a new adapter without touching the domain.

Rationale: [ADR-0002](adr/0002-hexagonal-architecture.md). The rules are enforced on every build with ArchUnit ([ADR-0005](adr/0005-spring-boot-4-and-archunit.md)).

## 4. FHIR and AI

**FHIR R4** is the language used to exchange data with the wider healthcare ecosystem. It is treated as an external format: an adapter translates between `org.hl7.fhir.r4.model.Patient` and the domain `Patient`. This keeps the domain small and independent of a large library.

| Domain concept | FHIR R4 resource |
|---|---|
| Patient | `Patient` |
| Emergency episode | `Encounter` (class = `EMER`) |
| Triage priority | `Observation` or `Encounter.priority` |
| Lab results | `Observation` (category = `laboratory`) |
| Prior diagnoses | `Condition` |
| Admission decision | `Encounter.hospitalization` + event |

**AI** is just another outbound adapter (e.g. `port.out.TriageAdvisor`). It plays the clinical staff of the simulated circuit, without human confirmation ([ADR-0018](adr/0018-simulated-clinical-staff.md)). In triage it chooses discriminators and the domain rules compute the priority; if no discriminator can be obtained, for example because the LLM is unavailable, the case receives a default priority. The provider (Claude, Ollama or Bedrock) is selected through configuration via Spring AI.

## 5. Adding a new module

Example: inpatient care (`inpatient`).

1. Create the `inpatient/` directory with its service(s), following the same hexagonal structure.
2. Consume the relevant events (e.g. `AdmissionDecided`) from an `in/messaging` adapter.
3. Publish its own events (e.g. `PatientDischarged`).
4. Never import code from `emergency/`. Only `shared-kernel` and event contracts are shared.
5. Add an ADR and a roadmap section.

An ArchUnit rule in the `HexagonalArchitectureTest` of each service fails the build if a service imports code from another service or module; only `shared-kernel` is allowed.

## 6. Security

Spring Security 7 as an OAuth2/JWT resource server; locally, Keycloak issues the tokens ([ADR-0013](adr/0013-jwt-resource-server-with-keycloak.md)). Roles: `ADMISSION_CLERK`, required to register an arrival. The local realm also defines `TRIAGE_NURSE`, which no endpoint requires: the AI plays the clinical staff (ADR-0018).

## 7. Deployment

Locally, Docker Compose (`infrastructure/local/compose.yaml`) runs Kafka in KRaft mode, a HAPI FHIR R4 server, Kafka UI ([ADR-0006](adr/0006-local-development-infrastructure.md)) and Keycloak as the identity provider ([ADR-0013](adr/0013-jwt-resource-server-with-keycloak.md)). Services currently run on the developer machine or in a codespace with the Maven wrapper.

The planned stages are the full platform in containers (local or Codespaces), then Amazon ECS on Fargate, then Amazon EKS ([roadmap](roadmap.md#deployment)). For AWS, Amazon MSK and HealthLake or a containerized HAPI server will be evaluated in a dedicated ADR.
