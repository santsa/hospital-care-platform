package com.hospitalcare.emergency.arrival.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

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
}
