package com.hospitalcare.emergency.arrival.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.arrival.adapter.out.kafka.KafkaArrivalEventPublisher;
import com.hospitalcare.emergency.arrival.application.port.out.ArrivalEventPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.kafka.bootstrap-servers=localhost:9092")
class ArrivalEventPublisherConfigurationTest {

    @Autowired
    private ArrivalEventPublisher arrivalEventPublisher;

    @Test
    void publishes_arrival_events_to_kafka_when_a_broker_is_configured() {
        assertThat(arrivalEventPublisher).isInstanceOf(KafkaArrivalEventPublisher.class);
    }
}
