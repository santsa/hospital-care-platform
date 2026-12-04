package com.hospitalcare.emergency.arrival.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PatientTest {

    @Test
    void creates_patient_with_identifier_name_and_birth_date() {
        LocalDate birthDate = LocalDate.of(1980, 5, 17);

        Patient patient = new Patient("MRN-000123", "Jane", "Doe", birthDate);

        assertThat(patient.medicalRecordNumber()).isEqualTo("MRN-000123");
        assertThat(patient.givenName()).isEqualTo("Jane");
        assertThat(patient.familyName()).isEqualTo("Doe");
        assertThat(patient.birthDate()).isEqualTo(birthDate);
    }
}
