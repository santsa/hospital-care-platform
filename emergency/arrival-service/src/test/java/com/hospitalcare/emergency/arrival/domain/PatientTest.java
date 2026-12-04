package com.hospitalcare.emergency.arrival.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class PatientTest {

    private static final LocalDate BIRTH_DATE = LocalDate.of(1980, 5, 17);

    @Test
    void creates_patient_with_identifier_name_and_birth_date() {
        Patient patient = new Patient("MRN-000123", "Jane", "Doe", BIRTH_DATE);

        assertThat(patient.medicalRecordNumber()).isEqualTo("MRN-000123");
        assertThat(patient.givenName()).isEqualTo("Jane");
        assertThat(patient.familyName()).isEqualTo("Doe");
        assertThat(patient.birthDate()).isEqualTo(BIRTH_DATE);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejects_patient_without_medical_record_number(String medicalRecordNumber) {
        assertThatThrownBy(() -> new Patient(medicalRecordNumber, "Jane", "Doe", BIRTH_DATE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Medical record number is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejects_patient_without_given_name(String givenName) {
        assertThatThrownBy(() -> new Patient("MRN-000123", givenName, "Doe", BIRTH_DATE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Given name is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejects_patient_without_family_name(String familyName) {
        assertThatThrownBy(() -> new Patient("MRN-000123", "Jane", familyName, BIRTH_DATE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Family name is required");
    }

    @Test
    void rejects_patient_without_birth_date() {
        assertThatThrownBy(() -> new Patient("MRN-000123", "Jane", "Doe", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Birth date is required");
    }
}
