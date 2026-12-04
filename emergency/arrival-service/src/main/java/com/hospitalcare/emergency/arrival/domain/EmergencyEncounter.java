package com.hospitalcare.emergency.arrival.domain;

import java.time.Clock;
import java.time.Instant;

/**
 * A single visit of a patient to the emergency department, from arrival onwards.
 *
 * <p>Instances are created only through {@link #open}.
 */
public final class EmergencyEncounter {

    private final Patient patient;
    private final String chiefComplaint;
    private final Instant arrivedAt;

    private EmergencyEncounter(Patient patient, String chiefComplaint, Instant arrivedAt) {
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
        if (patient == null) {
            throw new IllegalArgumentException("Patient is required");
        }
        if (chiefComplaint == null || chiefComplaint.isBlank()) {
            throw new IllegalArgumentException("Chief complaint is required");
        }
        return new EmergencyEncounter(patient, chiefComplaint, clock.instant());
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
}
