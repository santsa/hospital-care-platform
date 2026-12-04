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

class EmergencyEncounterTest {

    private static final Instant NOW = Instant.parse("2026-12-04T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final Patient PATIENT =
            Patient.register("MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), CLOCK);

    @Test
    void opens_encounter_for_patient_with_chief_complaint_and_arrival_time() {
        EmergencyEncounter encounter = EmergencyEncounter.open(PATIENT, "Chest pain", CLOCK);

        assertThat(encounter.patient()).isEqualTo(PATIENT);
        assertThat(encounter.chiefComplaint()).isEqualTo("Chest pain");
        assertThat(encounter.arrivedAt()).isEqualTo(NOW);
    }

    @Test
    void rejects_encounter_without_patient() {
        assertThatThrownBy(() -> EmergencyEncounter.open(null, "Chest pain", CLOCK))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Patient is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejects_encounter_without_chief_complaint(String chiefComplaint) {
        assertThatThrownBy(() -> EmergencyEncounter.open(PATIENT, chiefComplaint, CLOCK))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Chief complaint is required");
    }

    @Test
    void each_opened_encounter_has_its_own_identifier() {
        EmergencyEncounter first = EmergencyEncounter.open(PATIENT, "Chest pain", CLOCK);
        EmergencyEncounter second = EmergencyEncounter.open(PATIENT, "Chest pain", CLOCK);

        assertThat(first.id()).isNotNull();
        assertThat(second.id()).isNotEqualTo(first.id());
    }

    @Test
    void string_representation_exposes_only_the_encounter_identifier() {
        EmergencyEncounter encounter = EmergencyEncounter.open(PATIENT, "Chest pain", CLOCK);

        assertThat(encounter.toString())
                .isEqualTo("EmergencyEncounter[id=" + encounter.id().value() + "]")
                .doesNotContain("Chest pain", "MRN-000123");
    }
}
