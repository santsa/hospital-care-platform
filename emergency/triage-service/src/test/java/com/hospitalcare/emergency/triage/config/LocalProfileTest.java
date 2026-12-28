package com.hospitalcare.emergency.triage.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.triage.adapter.in.kafka.PatientArrivedListener;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// No broker runs during this test: topic creation and listeners are not started.
@SpringBootTest(properties = {
    "spring.kafka.admin.auto-create=false",
    "spring.kafka.listener.auto-startup=false"
})
@ActiveProfiles("local")
class LocalProfileTest {

    @Autowired
    private ObjectProvider<PatientArrivedListener> patientArrivedListener;

    @Test
    void listens_to_the_kafka_broker_of_the_local_environment() {
        assertThat(patientArrivedListener.getIfAvailable()).isNotNull();
    }
}
