package com.hospitalcare.emergency.arrival.adapter.out.kafka;

import com.hospitalcare.emergency.arrival.application.port.out.ArrivalEventPublisher;
import com.hospitalcare.emergency.arrival.domain.PatientArrived;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.json.JsonMapper;

/**
 * Publishes {@link PatientArrived} as JSON on the {@value #TOPIC} topic, keyed by encounter id so that the events of
 * one encounter keep their order. The call waits for the broker acknowledgement, so a failed send reaches the caller.
 */
public class KafkaArrivalEventPublisher implements ArrivalEventPublisher {

    public static final String TOPIC = "emergency.patient-arrived";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public KafkaArrivalEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(PatientArrived event) {
        String key = event.encounterId().value().toString();
        String payload = jsonMapper.writeValueAsString(PatientArrivedMessage.from(event));
        kafkaTemplate.send(TOPIC, key, payload).join();
    }
}
