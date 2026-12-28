package com.hospitalcare.emergency.triage.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseCommand;
import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseUseCase;
import com.hospitalcare.emergency.triage.application.port.out.TriageCaseRepository;
import com.hospitalcare.emergency.triage.domain.EncounterId;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

/**
 * Receives {@code PatientArrived} events from a real Kafka container, with the image of
 * {@code infrastructure/local/compose.yaml}.
 */
@SpringBootTest
@Testcontainers
class ReceivePatientArrivedIT {

    private static final String TOPIC = "emergency.patient-arrived";
    private static final String DEAD_LETTER_TOPIC = "emergency.patient-arrived.triage-dlt";
    private static final Duration TIMEOUT = Duration.ofSeconds(20);

    @Container
    private static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:4.4.0");

    @DynamicPropertySource
    static void infrastructureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
    }

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private TriageCaseRepository cases;

    @MockitoSpyBean
    private OpenTriageCaseUseCase openTriageCase;

    @Test
    void opens_a_triage_case_for_an_arrived_patient() {
        UUID encounterId = UUID.randomUUID();

        send(encounterId, patientArrived(encounterId));

        awaitCaseFor(encounterId);
    }

    @Test
    void moves_an_unreadable_message_to_the_dead_letter_topic_and_continues() {
        UUID unreadable = UUID.randomUUID();
        UUID next = UUID.randomUUID();

        send(unreadable, "not a PatientArrived message");
        send(next, patientArrived(next));

        assertThat(consumeDeadLetter(unreadable).value()).isEqualTo("not a PatientArrived message");
        awaitCaseFor(next);
    }

    @Test
    void retries_three_times_before_moving_a_failing_message_to_the_dead_letter_topic() {
        UUID encounterId = UUID.randomUUID();
        doThrow(new IllegalStateException("Store unavailable"))
                .when(openTriageCase).openTriageCase(commandFor(encounterId));

        send(encounterId, patientArrived(encounterId));

        assertThat(consumeDeadLetter(encounterId).value()).isEqualTo(patientArrived(encounterId));
        verify(openTriageCase, times(4)).openTriageCase(commandFor(encounterId));
    }

    private void send(UUID encounterId, String payload) {
        kafkaTemplate.send(TOPIC, encounterId.toString(), payload).join();
    }

    private void awaitCaseFor(UUID encounterId) {
        await().atMost(TIMEOUT).untilAsserted(
                () -> assertThat(cases.findByEncounterId(new EncounterId(encounterId))).isPresent());
    }

    private static OpenTriageCaseCommand commandFor(UUID encounterId) {
        return argThat(command -> command != null && encounterId.equals(command.encounterId()));
    }

    private static String patientArrived(UUID encounterId) {
        return """
                {
                  "eventType": "PatientArrived",
                  "encounterId": "%s",
                  "medicalRecordNumber": "MRN-IT-0001",
                  "chiefComplaint": "Chest pain",
                  "arrivedAt": "2026-12-28T10:00:00Z"
                }
                """.formatted(encounterId);
    }

    private static ConsumerRecord<String, String> consumeDeadLetter(UUID encounterId) {
        Map<String, Object> config = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "receive-patient-arrived-it-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (var consumer = new KafkaConsumer<>(config, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of(DEAD_LETTER_TOPIC));
            long deadline = System.nanoTime() + TIMEOUT.toNanos();
            while (System.nanoTime() < deadline) {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(500))) {
                    if (encounterId.toString().equals(record.key())) {
                        return record;
                    }
                }
            }
        }
        throw new AssertionError("No dead letter for encounter " + encounterId);
    }
}
