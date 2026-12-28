package com.hospitalcare.emergency.triage.adapter.in.kafka;

import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseUseCase;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Activates the Kafka listeners when {@code spring.kafka.bootstrap-servers} is set. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "spring.kafka", name = "bootstrap-servers")
public class KafkaListenerConfiguration {

    @Bean
    PatientArrivedListener patientArrivedListener(OpenTriageCaseUseCase openTriageCase) {
        return new PatientArrivedListener(openTriageCase);
    }
}
