package com.hospitalcare.emergency.arrival.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.arrival.adapter.out.fhir.FhirEncounterAdapter;
import com.hospitalcare.emergency.arrival.adapter.out.kafka.KafkaArrivalEventPublisher;
import com.hospitalcare.emergency.arrival.application.port.out.ArrivalEventPublisher;
import com.hospitalcare.emergency.arrival.application.port.out.EncounterRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// No broker runs during this test: topic creation at startup is turned off.
@SpringBootTest(properties = "spring.kafka.admin.auto-create=false")
@ActiveProfiles("local")
class LocalProfileTest {

    @Autowired
    private EncounterRepository encounterRepository;

    @Autowired
    private ArrivalEventPublisher arrivalEventPublisher;

    @Test
    void uses_the_fhir_server_and_the_kafka_broker_of_the_local_environment() {
        assertThat(encounterRepository).isInstanceOf(FhirEncounterAdapter.class);
        assertThat(arrivalEventPublisher).isInstanceOf(KafkaArrivalEventPublisher.class);
    }
}
