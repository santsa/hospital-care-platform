package com.hospitalcare.emergency.arrival.domain;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A person registered at the emergency department.
 *
 * <p>Instances are created only through {@link #register}, which enforces the invariants of the
 * patient record.
 */
public final class Patient {

    private final String medicalRecordNumber;
    private final String givenName;
    private final String familyName;
    private final LocalDate birthDate;

    private Patient(String medicalRecordNumber, String givenName, String familyName, LocalDate birthDate) {
        this.medicalRecordNumber = medicalRecordNumber;
        this.givenName = givenName;
        this.familyName = familyName;
        this.birthDate = birthDate;
    }

    /**
     * Registers a patient whose birth date is validated against the current date of the given clock.
     *
     * @param medicalRecordNumber hospital-wide medical record number (MRN)
     * @param givenName           given name
     * @param familyName          family name
     * @param birthDate           date of birth
     * @param clock               source of the current date
     * @return the registered patient
     * @throws IllegalArgumentException if any field is missing or the birth date is in the future
     */
    public static Patient register(
            String medicalRecordNumber, String givenName, String familyName, LocalDate birthDate, Clock clock) {
        requireText(medicalRecordNumber, "Medical record number");
        requireText(givenName, "Given name");
        requireText(familyName, "Family name");
        if (birthDate == null) {
            throw new IllegalArgumentException("Birth date is required");
        }
        if (birthDate.isAfter(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Birth date cannot be in the future");
        }
        return new Patient(medicalRecordNumber, givenName, familyName, birthDate);
    }

    public String medicalRecordNumber() {
        return medicalRecordNumber;
    }

    public String givenName() {
        return givenName;
    }

    public String familyName() {
        return familyName;
    }

    public LocalDate birthDate() {
        return birthDate;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Patient that
                && medicalRecordNumber.equals(that.medicalRecordNumber)
                && givenName.equals(that.givenName)
                && familyName.equals(that.familyName)
                && birthDate.equals(that.birthDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(medicalRecordNumber, givenName, familyName, birthDate);
    }

    @Override
    public String toString() {
        return "Patient[medicalRecordNumber=" + medicalRecordNumber + ", givenName=" + givenName
                + ", familyName=" + familyName + ", birthDate=" + birthDate + "]";
    }

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }
}
