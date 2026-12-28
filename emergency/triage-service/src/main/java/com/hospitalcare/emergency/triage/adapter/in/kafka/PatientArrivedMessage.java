package com.hospitalcare.emergency.triage.adapter.in.kafka;

import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseCommand;
import java.time.Instant;
import java.util.UUID;

/** Fields that triage reads from the {@code PatientArrived} JSON contract (see ADR-0011). */
record PatientArrivedMessage(
        UUID encounterId, String medicalRecordNumber, String chiefComplaint, Instant arrivedAt) {

    OpenTriageCaseCommand toCommand() {
        return new OpenTriageCaseCommand(encounterId, medicalRecordNumber, chiefComplaint, arrivedAt);
    }
}
