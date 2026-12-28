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
2. Consume `PatientArrived` from Kafka.
3. `TriageAdvisor` port and Spring AI 2.0 adapter.
4. Provider selectable per profile: Claude, Ollama and Bedrock.
5. Fallback behaviour when the AI is unavailable (rules only).
6. Publish `PatientTriaged`.
7. ArchUnit rule that forbids imports between services and modules (architecture, section 5). ✅
8. `EmergencyEncounter` identity equality and a factory to restore stored encounters, once triage reads encounters back (ADR-0008).

## Phase 4: Consultation, admission decision and AWS ⏳

To be detailed when phase 3 closes. Covers reading `Observation` and `Condition` from FHIR, the admission decision, the `AdmissionDecided` event and AWS deployment.

Integrations with external hospital systems, in this order:

1. **Medical imaging (DICOM)**, as a separate `imaging` module that other modules can reuse. Images stay in a PACS (e.g. Orthanc) and are read over DICOMweb through an outbound adapter; FHIR `ImagingStudy` and `DiagnosticReport` reference them, and a Kafka event announces the result. Only public, anonymized images are used.
2. **Laboratories**, through an integration engine such as Open Integration Engine, the open-source fork of Mirth Connect. Two channels, one per laboratory, show both standards: one receives HL7 v2 (`ORU^R01`, e.g. clinical chemistry) and the other FHIR R4 (e.g. microbiology). Both deliver FHIR resources to the platform.

Principles for every integration:

- FHIR R4 is the default format. HL7 v2 is accepted only at the boundary and translated to FHIR by the engine, so no service handles it.
- Kafka remains the channel between the platform's own services.

The PACS and the integration engine will be confirmed in ADRs when this work starts.

## Future modules ⏳

In this order, once the emergency module is complete:

1. `outpatient`: scheduled outpatient consultations. A consultation relies on the patient's history and free-text notes, so it is where AI assistance adds most (e.g. summarizing prior records or drafting the clinical note for the physician to review).
2. `inpatient`: inpatient care (consumes `AdmissionDecided`).
3. `obstetrics`: obstetric emergencies and labour ward.
4. `primary-care`: primary care and referrals.

### Shared clinical record (openEHR)

A long-term clinical record that every module can consult, planned together with `outpatient`:

- A dedicated service reacts to the platform's Kafka events, reads the related FHIR resources and stores each clinical document (e.g. a triage or consultation report) as an openEHR `COMPOSITION` in an openEHR server such as EHRbase.
- FHIR R4 remains the exchange format between systems; openEHR is the format of the long-term record. Events keep carrying identifiers, not clinical documents (ADR-0011).
- Modules read the record through that service, never from the openEHR server directly.

The design and the openEHR server will be confirmed in an ADR when this work starts.

See [architecture.md §5](architecture.md#5-adding-a-new-module).
