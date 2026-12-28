package com.hospitalcare.emergency.triage.adapter.in.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseCommand;
import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseUseCase;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PatientArrivedListenerTest {

    private static final OpenTriageCaseCommand EXPECTED_COMMAND = new OpenTriageCaseCommand(
            UUID.fromString("3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b"),
            "MRN-000123",
            "Chest pain",
            Instant.parse("2026-12-28T10:00:00Z"));

    private final List<OpenTriageCaseCommand> receivedCommands = new ArrayList<>();
    private final OpenTriageCaseUseCase openTriageCase = receivedCommands::add;
    private final PatientArrivedListener listener = new PatientArrivedListener(openTriageCase);

    @Test
    void opens_a_triage_case_from_the_patient_arrived_json_contract() {
        listener.onPatientArrived("""
                {
                  "eventType": "PatientArrived",
                  "encounterId": "3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b",
                  "medicalRecordNumber": "MRN-000123",
                  "chiefComplaint": "Chest pain",
                  "arrivedAt": "2026-12-28T10:00:00Z"
                }
                """);

        assertThat(receivedCommands).containsExactly(EXPECTED_COMMAND);
    }

    @Test
    void ignores_fields_it_does_not_know() {
        listener.onPatientArrived("""
                {
                  "eventType": "PatientArrived",
                  "encounterId": "3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b",
                  "medicalRecordNumber": "MRN-000123",
                  "chiefComplaint": "Chest pain",
                  "arrivedAt": "2026-12-28T10:00:00Z",
                  "arrivalMode": "AMBULANCE"
                }
                """);

        assertThat(receivedCommands).containsExactly(EXPECTED_COMMAND);
    }

    @Test
    void rejects_an_unreadable_message_without_exposing_its_content() {
        assertThatThrownBy(() -> listener.onPatientArrived("MRN-000123 is not JSON"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("PatientArrived message cannot be read");
        assertThat(receivedCommands).isEmpty();
    }
}
