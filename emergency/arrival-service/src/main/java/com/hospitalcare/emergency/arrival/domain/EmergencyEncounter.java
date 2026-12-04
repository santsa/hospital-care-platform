package com.hospitalcare.emergency.arrival.domain;

import static com.hospitalcare.emergency.arrival.domain.DomainPreconditions.requirePresent;
import static com.hospitalcare.emergency.arrival.domain.DomainPreconditions.requireText;

import java.time.Clock;
import java.time.Instant;

/**
 * A single visit of a patient to the emergency department, from arrival onwards.
 *
 * <p>Instances are created only through {@link #open}.
 */
public final class EmergencyEncounter {

    private final EncounterId id;
    private final Patient patient;
    private final String chiefComplaint;
    private final Instant arrivedAt;

    private EmergencyEncounter(EncounterId id, Patient patient, String chiefComplaint, Instant arrivedAt) {
        this.id = id;
        this.patient = patient;
        this.chiefComplaint = chiefComplaint;
        this.arrivedAt = arrivedAt;
    }

    /**
     * Opens an encounter for a patient who has just arrived at the emergency department.
     *
     * @param patient        the arriving patient
     * @param chiefComplaint reason for the visit as reported on arrival
     * @param clock          source of the arrival time
     * @return the opened encounter
     * @throws IllegalArgumentException if the patient or the chief complaint is missing
     */
    public static EmergencyEncounter open(Patient patient, String chiefComplaint, Clock clock) {
        requirePresent(patient, "Patient");
        requireText(chiefComplaint, "Chief complaint");
        return new EmergencyEncounter(EncounterId.generate(), patient, chiefComplaint, clock.instant());
    }

    public EncounterId id() {
        return id;
    }

    public Patient patient() {
        return patient;
    }

    public String chiefComplaint() {
        return chiefComplaint;
    }

    public Instant arrivedAt() {
        return arrivedAt;
    }

    /** Exposes only the encounter identifier so that clinical data does not leak into logs. */
    @Override
    public String toString() {
        return "EmergencyEncounter[id=" + id.value() + "]";
    }
}
