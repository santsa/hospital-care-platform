package com.hospitalcare.emergency.arrival.adapter.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.hospitalcare.emergency.arrival.domain.EncounterId;
import com.hospitalcare.emergency.arrival.domain.PatientArrived;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

class KafkaArrivalEventPublisherTest {

    private static final UUID ENCOUNTER_ID = UUID.fromString("3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b");
    private static final PatientArrived EVENT = new PatientArrived(
            new EncounterId(ENCOUNTER_ID), "MRN-000123", "Chest pain", Instant.parse("2026-12-04T10:00:00Z"));

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
    private final KafkaArrivalEventPublisher publisher = new KafkaArrivalEventPublisher(kafkaTemplate);

    @BeforeEach
    void acknowledgeSends() {
        given(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .willReturn(CompletableFuture.completedFuture(null));
    }

    @Test
    void publishes_to_the_patient_arrived_topic_keyed_by_encounter() {
        publisher.publish(EVENT);

        verify(kafkaTemplate).send(
                eq("emergency.patient-arrived"),
                eq(ENCOUNTER_ID.toString()),
                anyString());
    }

    @Test
    void serializes_the_event_as_the_patient_arrived_json_contract() {
        publisher.publish(EVENT);

        ArgumentCaptor<String> payload = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate).send(anyString(), anyString(), payload.capture());
        assertThat(payload.getValue()).isEqualToIgnoringWhitespace("""
                {
                  "eventType": "PatientArrived",
                  "encounterId": "3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b",
                  "medicalRecordNumber": "MRN-000123",
                  "chiefComplaint": "Chest pain",
                  "arrivedAt": "2026-12-04T10:00:00Z"
                }
                """);
    }
}
