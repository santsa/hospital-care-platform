# ADR-0017: Dead-letter topic for messages that cannot be processed

- **Status:** Accepted
- **Date:** 2026-12-28

## Context

`triage-service` opens a triage case for each `PatientArrived` event ([ADR-0011](0011-patient-arrived-event-on-kafka.md)). With the default Spring Kafka error handler, a message that keeps failing is attempted ten times without pause and then skipped, leaving only a log entry: the patient never reaches triage and nobody is told. Blocking the partition until the message succeeds is not acceptable either, because the patients behind it would wait.

Failures are of two kinds: invalid messages, which fail the same way every time, and transient ones, such as an unavailable store.

## Decision

A listener moves the messages it cannot process to a dead-letter topic named `<source topic>.<consumer>-dlt`, here `emergency.patient-arrived.triage-dlt`, keeping the original key and value. Invalid messages (`IllegalArgumentException`) are moved at once; any other failure is retried three times, one second apart, before the message is moved. The consumer declares the topic, so it is created at startup.

## Alternatives considered

- **Skipping the message and logging it:** no extra topic, but the arrival is lost unless someone reads the log and rebuilds the event.
- **Retrying indefinitely:** nothing is lost, but one invalid message stops every arrival in its partition.
- **Non-blocking retries with one topic per delay (`@RetryableTopic`):** later messages do not wait during retries, but it adds several topics and gives up ordering, for a delay of at most three seconds.
- **One dead-letter topic for the platform:** a single place to look, but it mixes contracts, owners and access rights of different services.

## Consequences

- ✅ An arrival that cannot be processed is kept and can be sent again once the cause is fixed.
- ✅ An invalid message does not delay the arrivals behind it.
- ✅ If the dead-letter topic is not available, the message is not acknowledged and is delivered again.
- ⚠️ Nothing watches the dead-letter topic yet. A real deployment needs an alert when it receives a message, and a procedure to send it again.
- ⚠️ Transient failures longer than the three retries also end in the dead-letter topic.
- ⚠️ The topic holds the same patient data as its source and needs the same access control and retention.

## References

- Spring for Apache Kafka, handling exceptions: https://docs.spring.io/spring-kafka/reference/kafka/annotation-error-handling.html
- [ADR-0011](0011-patient-arrived-event-on-kafka.md), [ADR-0014](0014-integration-tests-with-testcontainers.md).
