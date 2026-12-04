package com.hospitalcare.emergency.arrival.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class PatientTest {

    private static final LocalDate BIRTH_DATE = LocalDate.of(1980, 5, 17);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate TODAY = LocalDate.now(CLOCK);

    @Test
    void registers_patient_with_identifier_name_and_birth_date() {
        Patient patient = Patient.register("MRN-000123", "Jane", "Doe", BIRTH_DATE, CLOCK);

        assertThat(patient.medicalRecordNumber()).isEqualTo("MRN-000123");
        assertThat(patient.givenName()).isEqualTo("Jane");
        assertThat(patient.familyName()).isEqualTo("Doe");
        assertThat(patient.birthDate()).isEqualTo(BIRTH_DATE);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejects_patient_without_medical_record_number(String medicalRecordNumber) {
        assertThatThrownBy(() -> Patient.register(medicalRecordNumber, "Jane", "Doe", BIRTH_DATE, CLOCK))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Medical record number is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejects_patient_without_given_name(String givenName) {
        assertThatThrownBy(() -> Patient.register("MRN-000123", givenName, "Doe", BIRTH_DATE, CLOCK))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Given name is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejects_patient_without_family_name(String familyName) {
        assertThatThrownBy(() -> Patient.register("MRN-000123", "Jane", familyName, BIRTH_DATE, CLOCK))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Family name is required");
    }

    @Test
    void rejects_patient_without_birth_date() {
        assertThatThrownBy(() -> Patient.register("MRN-000123", "Jane", "Doe", null, CLOCK))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Birth date is required");
    }

    @Test
    void rejects_patient_born_in_the_future() {
        LocalDate tomorrow = TODAY.plusDays(1);

        assertThatThrownBy(() -> Patient.register("MRN-000123", "Jane", "Doe", tomorrow, CLOCK))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Birth date cannot be in the future");
    }

    @Test
    void registers_newborn_patient_born_today() {
        Patient patient = Patient.register("MRN-000124", "Baby", "Doe", TODAY, CLOCK);

        assertThat(patient.birthDate()).isEqualTo(TODAY);
    }

    @Test
    void patients_with_the_same_medical_record_number_are_the_same_patient() {
        Patient registered = Patient.register("MRN-000123", "Jane", "Doe", BIRTH_DATE, CLOCK);
        Patient corrected = Patient.register("MRN-000123", "Janet", "Doe", BIRTH_DATE, CLOCK);

        assertThat(corrected).isEqualTo(registered).hasSameHashCodeAs(registered);
    }

    @Test
    void patients_with_different_medical_record_numbers_are_different_patients() {
        Patient first = Patient.register("MRN-000123", "Jane", "Doe", BIRTH_DATE, CLOCK);
        Patient second = Patient.register("MRN-000999", "Jane", "Doe", BIRTH_DATE, CLOCK);

        assertThat(second).isNotEqualTo(first);
    }

    @Test
    void string_representation_exposes_only_the_medical_record_number() {
        Patient patient = Patient.register("MRN-000123", "Jane", "Doe", BIRTH_DATE, CLOCK);

        assertThat(patient.toString())
                .isEqualTo("Patient[medicalRecordNumber=MRN-000123]")
                .doesNotContain("Jane", "Doe", BIRTH_DATE.toString());
    }
}
