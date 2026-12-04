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
        if (medicalRecordNumber == null || medicalRecordNumber.isBlank()) {
            throw new IllegalArgumentException("Medical record number is required");
        }
        if (givenName == null || givenName.isBlank()) {
            throw new IllegalArgumentException("Given name is required");
        }
    }
}
