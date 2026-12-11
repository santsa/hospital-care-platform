# ADR-0011: PatientArrived event on Kafka

- **Status:** Proposed
- **Date:** 2026-12-11

## Context

Triage (phase 3) must start as soon as a patient is registered, without the arrival service calling it directly. The local infrastructure provides a Kafka broker ([ADR-0006](0006-local-development-infrastructure.md)). The application layer already publishes a `PatientArrived` domain event through the outbound port `ArrivalEventPublisher` after the encounter is stored. The message format becomes a contract with every consumer, and it travels outside the FHIR server, which is the system of record for patient data.

## Decision

The Kafka adapter publishes `PatientArrived` on the topic `emergency.patient-arrived` (`<module>.<event-in-kebab-case>`), keyed by encounter id so that events of one encounter stay in order within a partition. The value is JSON with string fields: `eventType`, `encounterId`, `medicalRecordNumber`, `chiefComplaint` and `arrivedAt` (ISO-8601 UTC). It carries no name or birth date; consumers read demographics from FHIR by medical record number. The adapter waits for the broker acknowledgement, so a failed send reaches the caller. It is active when `spring.kafka.bootstrap-servers` is set and declares the topic (3 partitions) so it is created at startup; otherwise events are written to the log.

## Alternatives considered

- **Spring Kafka `JsonSerializer` with type headers:** less code, but ties consumers to Java class names in headers and to a Spring-specific format.
- **Avro or Protobuf with a schema registry:** enforces compatibility between producers and consumers, but adds infrastructure not justified with a single consumer; it can be adopted when more services consume events.
- **Transactional outbox:** guarantees that a stored encounter always produces its event, but needs a database table and a relay process the service does not have yet.
- **Full patient data in the event:** consumers would not need FHIR, but personal data would be copied to every topic retention and consumer.

## Consequences

- ✅ Triage and later services react to arrivals without coupling to the arrival service.
- ✅ The JSON contract is fixed by a unit test, so a field rename fails the build before it breaks a consumer.
- ✅ Events carry only identifiers and the chief complaint.
- ⚠️ The encounter is stored before the event is sent: if Kafka fails, the request returns an error although the encounter exists on FHIR. An outbox is the planned remedy when this becomes a real risk.
- ⚠️ When the broker is unreachable, a request waits up to the producer `max.block.ms` (60 s by default) before failing.
- ⚠️ Publishing against a real broker is verified with Testcontainers in phase 2, item 7.

## References

- Spring for Apache Kafka, sending messages: https://docs.spring.io/spring-kafka/reference/kafka/sending-messages.html
- Spring for Apache Kafka, configuring topics: https://docs.spring.io/spring-kafka/reference/kafka/configuring-topics.html
- Transactional outbox pattern: https://microservices.io/patterns/data/transactional-outbox.html
- [ADR-0006](0006-local-development-infrastructure.md), [ADR-0009](0009-framework-free-application-layer.md), [ADR-0010](0010-fhir-persistence-of-arrivals.md).
