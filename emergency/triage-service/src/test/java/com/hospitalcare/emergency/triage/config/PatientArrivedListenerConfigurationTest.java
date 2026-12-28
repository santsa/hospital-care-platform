package com.hospitalcare.emergency.triage.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.triage.adapter.in.kafka.PatientArrivedListener;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;

// No broker runs during this test: topic creation and listeners are not started.
@SpringBootTest(properties = {
    "spring.kafka.bootstrap-servers=localhost:9092",
    "spring.kafka.admin.auto-create=false",
    "spring.kafka.listener.auto-startup=false"
})
class PatientArrivedListenerConfigurationTest {

    @Autowired
    private PatientArrivedListener patientArrivedListener;

    @Autowired
    private KafkaListenerEndpointRegistry listeners;

    @Autowired
    private NewTopic patientArrivedDeadLetterTopic;

    @Test
    void listens_to_patient_arrived_as_the_triage_consumer_group() {
        assertThat(patientArrivedListener).isNotNull();
        assertThat(listeners.getListenerContainers()).singleElement().satisfies(container -> {
            assertThat(container.getContainerProperties().getTopics()).containsExactly("emergency.patient-arrived");
            assertThat(container.getGroupId()).isEqualTo("emergency-triage-service");
        });
    }

    @Test
    void declares_the_dead_letter_topic_so_it_is_created_at_startup() {
        assertThat(patientArrivedDeadLetterTopic.name()).isEqualTo("emergency.patient-arrived.triage-dlt");
    }
}
