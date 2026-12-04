package com.hospitalcare.emergency.arrival.application.port.in;

import java.time.LocalDate;

/**
 * Data captured by the admission clerk when a patient arrives at the emergency department.
 *
 * @param medicalRecordNumber hospital-wide medical record number (MRN)
 * @param givenName           given name
 * @param familyName          family name
 * @param birthDate           date of birth
 * @param chiefComplaint      reason for the visit as reported on arrival
 */
public record RegisterArrivalCommand(
        String medicalRecordNumber, String givenName, String familyName, LocalDate birthDate, String chiefComplaint) {
}
