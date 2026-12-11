package com.hospitalcare.emergency.arrival.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.arrival.adapter.out.kafka.KafkaArrivalEventPublisher;
import com.hospitalcare.emergency.arrival.application.port.out.ArrivalEventPublisher;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// No broker runs during this test: topic creation at startup is turned off.
@SpringBootTest(properties = {
    "spring.kafka.bootstrap-servers=localhost:9092",
    "spring.kafka.admin.auto-create=false"
})
class ArrivalEventPublisherConfigurationTest {

    @Autowired
    private ArrivalEventPublisher arrivalEventPublisher;

    @Autowired
    private NewTopic patientArrivedTopic;

    @Test
    void publishes_arrival_events_to_kafka_when_a_broker_is_configured() {
        assertThat(arrivalEventPublisher).isInstanceOf(KafkaArrivalEventPublisher.class);
    }

    @Test
    void declares_the_patient_arrived_topic_so_it_is_created_at_startup() {
        assertThat(patientArrivedTopic.name()).isEqualTo("emergency.patient-arrived");
    }
}
