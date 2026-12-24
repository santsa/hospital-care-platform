package com.hospitalcare.emergency.triage.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseCommand;
import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseUseCase;
import com.hospitalcare.emergency.triage.domain.EncounterId;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OpenTriageCaseServiceTest {

    private static final UUID ENCOUNTER_ID = UUID.fromString("3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b");
    private static final UUID OTHER_ENCOUNTER_ID = UUID.fromString("7c1d2e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f");
    private static final Instant ARRIVED_AT = Instant.parse("2026-12-24T10:00:00Z");

    private final InMemoryTriageCaseRepository cases = new InMemoryTriageCaseRepository();
    private final OpenTriageCaseUseCase openTriageCase = new OpenTriageCaseService(cases);

    @Test
    void stores_a_case_for_the_arrived_patient() {
        openTriageCase.openTriageCase(
                new OpenTriageCaseCommand(ENCOUNTER_ID, "MRN-000123", "Chest pain", ARRIVED_AT));

        assertThat(cases.all()).singleElement().satisfies(stored -> {
            assertThat(stored.encounterId()).isEqualTo(new EncounterId(ENCOUNTER_ID));
            assertThat(stored.medicalRecordNumber()).isEqualTo("MRN-000123");
            assertThat(stored.chiefComplaint()).isEqualTo("Chest pain");
            assertThat(stored.arrivedAt()).isEqualTo(ARRIVED_AT);
        });
    }

    @Test
    void stores_a_single_case_when_the_same_arrival_is_received_twice() {
        OpenTriageCaseCommand command =
                new OpenTriageCaseCommand(ENCOUNTER_ID, "MRN-000123", "Chest pain", ARRIVED_AT);

        openTriageCase.openTriageCase(command);
        openTriageCase.openTriageCase(command);

        assertThat(cases.all()).hasSize(1);
    }

    @Test
    void stores_one_case_per_encounter_of_the_same_patient() {
        openTriageCase.openTriageCase(
                new OpenTriageCaseCommand(ENCOUNTER_ID, "MRN-000123", "Chest pain", ARRIVED_AT));
        openTriageCase.openTriageCase(
                new OpenTriageCaseCommand(OTHER_ENCOUNTER_ID, "MRN-000123", "Cough", ARRIVED_AT));

        assertThat(cases.all()).hasSize(2);
    }

    @Test
    void accepts_a_chief_complaint_without_a_matching_flowchart() {
        openTriageCase.openTriageCase(
                new OpenTriageCaseCommand(ENCOUNTER_ID, "MRN-000123", "Twisted ankle", ARRIVED_AT));

        assertThat(cases.all()).singleElement()
                .satisfies(stored -> assertThat(stored.chiefComplaint()).isEqualTo("Twisted ankle"));
    }

    @Test
    void stores_nothing_when_arrival_data_is_invalid() {
        OpenTriageCaseCommand withoutChiefComplaint =
                new OpenTriageCaseCommand(ENCOUNTER_ID, "MRN-000123", " ", ARRIVED_AT);

        assertThatThrownBy(() -> openTriageCase.openTriageCase(withoutChiefComplaint))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Chief complaint is required");
        assertThat(cases.all()).isEmpty();
    }
}
