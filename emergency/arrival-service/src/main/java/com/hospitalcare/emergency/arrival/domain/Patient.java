package com.hospitalcare.emergency.arrival.domain;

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

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }
}
