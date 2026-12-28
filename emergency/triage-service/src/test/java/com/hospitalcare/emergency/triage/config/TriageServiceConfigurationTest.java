package com.hospitalcare.emergency.triage.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.triage.adapter.in.kafka.PatientArrivedListener;
import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseCommand;
import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseUseCase;
import com.hospitalcare.emergency.triage.application.port.out.TriageCaseRepository;
import com.hospitalcare.emergency.triage.domain.EncounterId;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TriageServiceConfigurationTest {

    @Autowired
    private OpenTriageCaseUseCase openTriageCase;

    @Autowired
    private TriageCaseRepository cases;

    @Autowired
    private ObjectProvider<PatientArrivedListener> patientArrivedListener;

    @Test
    void opens_a_triage_case_through_the_application_context() {
        UUID encounterId = UUID.fromString("3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b");

        openTriageCase.openTriageCase(new OpenTriageCaseCommand(
                encounterId, "MRN-000123", "Chest pain", Instant.parse("2026-12-28T10:00:00Z")));

        assertThat(cases.findByEncounterId(new EncounterId(encounterId))).isPresent();
    }

    @Test
    void does_not_listen_to_kafka_when_no_broker_is_configured() {
        assertThat(patientArrivedListener.getIfAvailable()).isNull();
    }
}
