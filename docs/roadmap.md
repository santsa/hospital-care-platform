# Roadmap

Development is organized in incremental phases. Each phase is delivered through small PRs, and relevant decisions are recorded as ADRs.

Legend: ✅ done · 🚧 in progress · ⏳ planned

## Phase 1: Foundations and documentation ✅

| PR | Scope | Status |
|---|---|---|
| 1 | README, `CLAUDE.md`, `architecture.md`, this roadmap, ADRs 0001-0004 | ✅ |
| 2 | Maven multi-module skeleton (`shared-kernel` + `emergency/arrival-service`), Maven Wrapper, ArchUnit rules, ADR 0005 | ✅ |
| 3 | Docker Compose with Kafka (KRaft), HAPI FHIR R4 and Kafka UI for local development, ADR 0006 | ✅ |

## Phase 2: Emergency arrival (`arrival-service`) with TDD ✅

1. Test-driven domain: `Patient`, `EmergencyEncounter`, invariants. ✅
2. Inbound port `RegisterArrivalUseCase` and application service. ✅
3. REST adapter `POST /arrivals`. ✅
4. FHIR adapter: `Patient` and `Encounter` on HAPI FHIR. ✅
5. Kafka adapter: publish `PatientArrived`. ✅
6. Basic Spring Security (JWT, `ADMISSION_CLERK` role). ✅
7. Integration tests with Testcontainers. ✅

## Phase 3: AI-assisted Manchester triage (`triage-service`) 🚧

1. Domain: presentation flowcharts, discriminators and priorities (deterministic, thoroughly tested rules). ✅
2. Consume `PatientArrived` from Kafka. ✅
3. `TriageAdvisor` port and Spring AI 2.0 adapter.
4. Provider selectable per profile: Claude, Ollama and Bedrock.
5. Fallback behaviour when the AI is unavailable (rules only).
6. Publish `PatientTriaged`.
7. ArchUnit rule that forbids imports between services and modules (architecture, section 5). ✅
8. `EmergencyEncounter` identity equality and a factory to restore stored encounters, once triage reads encounters back (ADR-0008).
9. REST API for the triage nurse: list the open cases, read the suggested discriminators and confirm them (`TRIAGE_NURSE` role, ADR-0018).
10. Simple web page on top of that API: waiting list with priority colours and confirmation of the discriminators. The front-end technology is decided in an ADR when it starts.

## Phase 4: Consultation and admission decision ⏳

To be detailed when phase 3 closes. Covers reading `Observation` and `Condition` from FHIR, the admission decision and the `AdmissionDecided` event.

## After the emergency module ⏳

In this order:

1. `outpatient`: scheduled outpatient consultations, together with the shared clinical record described below. A consultation relies on the patient's history and free-text notes, so it is where AI assistance adds most (e.g. summarizing prior records or drafting the clinical note for the physician to review). Retrieval-augmented generation (RAG) is evaluated here, where clinical guidelines and long histories have to be searched; the triage flowcharts are few enough to fit in the prompt.
2. Deployment of the platform, in the three stages described below.
3. `imaging`: medical imaging (DICOM), reusable by the other modules. Images stay in a PACS (e.g. Orthanc) and are read over DICOMweb through an outbound adapter; FHIR `ImagingStudy` and `DiagnosticReport` reference them, and a Kafka event announces the result. Only public, anonymized images are used.
4. Laboratory integration, through an integration engine such as Open Integration Engine, the open-source fork of Mirth Connect. Two channels, one per laboratory, show both standards: one receives HL7 v2 (`ORU^R01`, e.g. clinical chemistry) and the other FHIR R4 (e.g. microbiology). Both deliver FHIR resources to the platform.
5. `inpatient`: inpatient care (consumes `AdmissionDecided`).
6. `obstetrics`: obstetric emergencies and labour ward.
7. `primary-care`: primary care and referrals.

Until the laboratory integration exists, the results that the emergency consultation reads are synthetic FHIR resources.

### Shared clinical record (openEHR)

A long-term clinical record that every module can consult:

- A dedicated service reacts to the platform's Kafka events, reads the related FHIR resources and stores each clinical document (e.g. a triage or consultation report) as an openEHR `COMPOSITION` in an openEHR server such as EHRbase.
- Modules read the record through that service, never from the openEHR server directly.

### Deployment

Each stage runs the same container images and adds one level of complexity:

1. **Local or GitHub Codespaces:** every service is packaged as a container image and the whole platform starts with Docker Compose, next to the infrastructure it already provides.
2. **Amazon ECS on Fargate:** first AWS deployment, defined as infrastructure as code, with managed or containerized replacements for Kafka, the FHIR server and Keycloak.
3. **Amazon EKS:** the same platform on Kubernetes.

AWS environments are created on demand and destroyed after use to keep costs low. ADRs will record the infrastructure-as-code tool, the managed services and what EKS adds over ECS.

### Principles for data exchange

- FHIR R4 is the exchange format between systems; openEHR is the format of the long-term record. An ADR defines which of the two is authoritative for each kind of data.
- HL7 v2 is accepted only at the boundary and translated to FHIR by the integration engine, so no service handles it.
- Kafka remains the channel between the platform's own services. Events keep carrying identifiers, not clinical documents (ADR-0011).

The openEHR server, the PACS and the integration engine will be confirmed in ADRs when each piece of work starts.

See [architecture.md §5](architecture.md#5-adding-a-new-module).
