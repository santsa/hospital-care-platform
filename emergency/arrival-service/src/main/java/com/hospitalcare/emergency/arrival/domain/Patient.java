package com.hospitalcare.emergency.arrival.domain;

import java.time.Clock;
import java.time.LocalDate;

/**
 * A person registered at the emergency department.
 *
 * @param medicalRecordNumber hospital-wide medical record number (MRN)
 * @param givenName           given name
 * @param familyName          family name
 * @param birthDate           date of birth
 */
public record Patient(String medicalRecordNumber, String givenName, String familyName, LocalDate birthDate) {

    public Patient {
        requireText(medicalRecordNumber, "Medical record number");
        requireText(givenName, "Given name");
        requireText(familyName, "Family name");
        if (birthDate == null) {
            throw new IllegalArgumentException("Birth date is required");
        }
    }

    /**
     * Registers a patient whose birth date is validated against the current date of the given clock.
     *
     * @throws IllegalArgumentException if any field is missing or the birth date is in the future
     */
    public static Patient register(
            String medicalRecordNumber, String givenName, String familyName, LocalDate birthDate, Clock clock) {
        Patient patient = new Patient(medicalRecordNumber, givenName, familyName, birthDate);
        if (birthDate.isAfter(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Birth date cannot be in the future");
        }
        return patient;
    }

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }
}
