package com.hospitalcare.emergency.arrival.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class PatientArrivedTest {

    private static final Instant NOW = Instant.parse("2026-12-04T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void describes_the_arrival_of_an_opened_encounter() {
        Patient patient = Patient.register("MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), CLOCK);
        EmergencyEncounter encounter = EmergencyEncounter.open(patient, "Chest pain", CLOCK);

        PatientArrived event = PatientArrived.of(encounter);

        assertThat(event.encounterId()).isEqualTo(encounter.id());
        assertThat(event.medicalRecordNumber()).isEqualTo("MRN-000123");
        assertThat(event.chiefComplaint()).isEqualTo("Chest pain");
        assertThat(event.arrivedAt()).isEqualTo(NOW);
    }
}
