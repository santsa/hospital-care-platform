package com.hospitalcare.emergency.arrival.adapter.out.kafka;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.hospitalcare.emergency.arrival.domain.PatientArrived;

/** JSON contract of the {@code PatientArrived} event published on Kafka (see ADR-0011). */
@JsonPropertyOrder({"eventType", "encounterId", "medicalRecordNumber", "chiefComplaint", "arrivedAt"})
record PatientArrivedMessage(
        String eventType, String encounterId, String medicalRecordNumber, String chiefComplaint, String arrivedAt) {

    static final String EVENT_TYPE = "PatientArrived";

    static PatientArrivedMessage from(PatientArrived event) {
        return new PatientArrivedMessage(
                EVENT_TYPE,
                event.encounterId().value().toString(),
                event.medicalRecordNumber(),
                event.chiefComplaint(),
                event.arrivedAt().toString());
    }
}
