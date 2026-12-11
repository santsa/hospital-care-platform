package com.hospitalcare.emergency.arrival.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalCommand;
import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalUseCase;
import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;
import com.hospitalcare.emergency.arrival.domain.EncounterId;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class RegisterArrivalServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-04T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private final InMemoryEncounterRepository encounters = new InMemoryEncounterRepository();
    private final RecordingArrivalEventPublisher events = new RecordingArrivalEventPublisher();
    private final RegisterArrivalUseCase registerArrival = new RegisterArrivalService(encounters, events, CLOCK);

    @Test
    void registers_arrival_and_stores_the_opened_encounter() {
        RegisterArrivalCommand command = new RegisterArrivalCommand(
                "MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), "Chest pain");

        EncounterId id = registerArrival.registerArrival(command);

        EmergencyEncounter stored = encounters.findById(id).orElseThrow();
        assertThat(stored.patient().medicalRecordNumber()).isEqualTo("MRN-000123");
        assertThat(stored.chiefComplaint()).isEqualTo("Chest pain");
        assertThat(stored.arrivedAt()).isEqualTo(NOW);
    }

    @Test
    void stores_nothing_when_arrival_data_is_invalid() {
        RegisterArrivalCommand withoutChiefComplaint = new RegisterArrivalCommand(
                "MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), " ");

        assertThatThrownBy(() -> registerArrival.registerArrival(withoutChiefComplaint))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Chief complaint is required");
        assertThat(encounters.all()).isEmpty();
        assertThat(events.published()).isEmpty();
    }

    @Test
    void publishes_patient_arrived_for_the_stored_encounter() {
        RegisterArrivalCommand command = new RegisterArrivalCommand(
                "MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), "Chest pain");

        EncounterId id = registerArrival.registerArrival(command);

        assertThat(events.published()).singleElement().satisfies(event -> {
            assertThat(event.encounterId()).isEqualTo(id);
            assertThat(event.medicalRecordNumber()).isEqualTo("MRN-000123");
            assertThat(event.chiefComplaint()).isEqualTo("Chest pain");
            assertThat(event.arrivedAt()).isEqualTo(NOW);
        });
    }
}
