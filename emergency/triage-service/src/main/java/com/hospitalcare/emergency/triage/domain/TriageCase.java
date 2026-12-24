package com.hospitalcare.emergency.triage.domain;

import static com.hospitalcare.emergency.triage.domain.DomainPreconditions.requirePresent;
import static com.hospitalcare.emergency.triage.domain.DomainPreconditions.requireText;

import java.time.Instant;

/**
 * Triage of one emergency encounter, opened when the patient arrives and pending until a priority is assigned.
 *
 * <p>There is one case per encounter, so cases are equal when they belong to the same encounter.
 */
public final class TriageCase {

    private final EncounterId encounterId;
    private final String medicalRecordNumber;
    private final String chiefComplaint;
    private final Instant arrivedAt;

    private TriageCase(
            EncounterId encounterId, String medicalRecordNumber, String chiefComplaint, Instant arrivedAt) {
        this.encounterId = encounterId;
        this.medicalRecordNumber = medicalRecordNumber;
        this.chiefComplaint = chiefComplaint;
        this.arrivedAt = arrivedAt;
    }

    /**
     * Opens the triage case of a patient who has arrived at the emergency department.
     *
     * @param encounterId         encounter opened on arrival
     * @param medicalRecordNumber hospital-wide medical record number (MRN)
     * @param chiefComplaint      reason for the visit as reported on arrival
     * @param arrivedAt           arrival time, from which the waiting time counts
     * @return the opened case
     * @throws IllegalArgumentException if any value is missing
     */
    public static TriageCase open(
            EncounterId encounterId, String medicalRecordNumber, String chiefComplaint, Instant arrivedAt) {
        requirePresent(encounterId, "Encounter id");
        requireText(medicalRecordNumber, "Medical record number");
        requireText(chiefComplaint, "Chief complaint");
        requirePresent(arrivedAt, "Arrival time");
        return new TriageCase(encounterId, medicalRecordNumber, chiefComplaint, arrivedAt);
    }

    public EncounterId encounterId() {
        return encounterId;
    }

    public String medicalRecordNumber() {
        return medicalRecordNumber;
    }

    public String chiefComplaint() {
        return chiefComplaint;
    }

    public Instant arrivedAt() {
        return arrivedAt;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TriageCase that && encounterId.equals(that.encounterId);
    }

    @Override
    public int hashCode() {
        return encounterId.hashCode();
    }

    /** Exposes only the encounter identifier so that clinical data does not leak into logs. */
    @Override
    public String toString() {
        return "TriageCase[encounterId=" + encounterId.value() + "]";
    }
}
