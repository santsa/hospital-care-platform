package com.hospitalcare.emergency.triage.application.port.in;

import java.time.Instant;
import java.util.UUID;

/**
 * Arrival data needed to open a triage case.
 *
 * @param encounterId         identifier of the encounter opened on arrival
 * @param medicalRecordNumber hospital-wide medical record number (MRN)
 * @param chiefComplaint      reason for the visit as reported on arrival
 * @param arrivedAt           arrival time
 */
public record OpenTriageCaseCommand(
        UUID encounterId, String medicalRecordNumber, String chiefComplaint, Instant arrivedAt) {
}
