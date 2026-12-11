package com.hospitalcare.emergency.arrival.domain;

import java.time.Instant;

/**
 * Domain event: a patient has arrived at the emergency department and an encounter has been opened.
 *
 * <p>Carries only what downstream services need to start triage. Names and birth dates stay out of the event;
 * consumers look them up on the FHIR server by medical record number.
 *
 * @param encounterId         identifier of the opened encounter
 * @param medicalRecordNumber hospital-wide medical record number (MRN)
 * @param chiefComplaint      reason for the visit as reported on arrival
 * @param arrivedAt           arrival time
 */
public record PatientArrived(
        EncounterId encounterId, String medicalRecordNumber, String chiefComplaint, Instant arrivedAt) {

    public static PatientArrived of(EmergencyEncounter encounter) {
        return new PatientArrived(
                encounter.id(),
                encounter.patient().medicalRecordNumber(),
                encounter.chiefComplaint(),
                encounter.arrivedAt());
    }
}
