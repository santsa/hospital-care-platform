package com.hospitalcare.emergency.triage.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TriageCaseTest {

    private static final EncounterId ENCOUNTER_ID =
            new EncounterId(UUID.fromString("3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b"));
    private static final EncounterId OTHER_ENCOUNTER_ID =
            new EncounterId(UUID.fromString("7c1d2e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f"));
    private static final Instant ARRIVED_AT = Instant.parse("2026-12-24T10:00:00Z");

    @Test
    void opens_case_for_the_encounter_of_an_arrived_patient() {
        TriageCase triageCase = TriageCase.open(ENCOUNTER_ID, "MRN-000123", "Chest pain", ARRIVED_AT);

        assertThat(triageCase.encounterId()).isEqualTo(ENCOUNTER_ID);
        assertThat(triageCase.medicalRecordNumber()).isEqualTo("MRN-000123");
        assertThat(triageCase.chiefComplaint()).isEqualTo("Chest pain");
        assertThat(triageCase.arrivedAt()).isEqualTo(ARRIVED_AT);
    }

    @Test
    void rejects_case_without_encounter() {
        assertThatThrownBy(() -> TriageCase.open(null, "MRN-000123", "Chest pain", ARRIVED_AT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Encounter id is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejects_case_without_medical_record_number(String medicalRecordNumber) {
        assertThatThrownBy(() -> TriageCase.open(ENCOUNTER_ID, medicalRecordNumber, "Chest pain", ARRIVED_AT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Medical record number is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejects_case_without_chief_complaint(String chiefComplaint) {
        assertThatThrownBy(() -> TriageCase.open(ENCOUNTER_ID, "MRN-000123", chiefComplaint, ARRIVED_AT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Chief complaint is required");
    }

    @Test
    void rejects_case_without_arrival_time() {
        assertThatThrownBy(() -> TriageCase.open(ENCOUNTER_ID, "MRN-000123", "Chest pain", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Arrival time is required");
    }

    @Test
    void cases_of_the_same_encounter_are_equal() {
        TriageCase first = TriageCase.open(ENCOUNTER_ID, "MRN-000123", "Chest pain", ARRIVED_AT);
        TriageCase second = TriageCase.open(ENCOUNTER_ID, "MRN-000123", "Cough", ARRIVED_AT);

        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @Test
    void cases_of_different_encounters_are_not_equal() {
        TriageCase first = TriageCase.open(ENCOUNTER_ID, "MRN-000123", "Chest pain", ARRIVED_AT);
        TriageCase second = TriageCase.open(OTHER_ENCOUNTER_ID, "MRN-000123", "Chest pain", ARRIVED_AT);

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void string_representation_exposes_only_the_encounter_identifier() {
        TriageCase triageCase = TriageCase.open(ENCOUNTER_ID, "MRN-000123", "Chest pain", ARRIVED_AT);

        assertThat(triageCase).hasToString("TriageCase[encounterId=3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b]");
    }
}
