package com.hospitalcare.emergency.arrival.adapter.out.memory;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;
import com.hospitalcare.emergency.arrival.domain.EncounterId;
import com.hospitalcare.emergency.arrival.domain.Patient;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InMemoryEncounterAdapterTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC);

    private final InMemoryEncounterAdapter adapter = new InMemoryEncounterAdapter();

    @Test
    void finds_a_saved_encounter_by_its_identifier() {
        Patient patient = Patient.register("MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), CLOCK);
        EmergencyEncounter encounter = EmergencyEncounter.open(patient, "Chest pain", CLOCK);

        adapter.save(encounter);

        assertThat(adapter.findById(encounter.id())).containsSame(encounter);
    }

    @Test
    void finds_nothing_for_an_unknown_identifier() {
        assertThat(adapter.findById(new EncounterId(UUID.randomUUID()))).isEmpty();
    }
}
