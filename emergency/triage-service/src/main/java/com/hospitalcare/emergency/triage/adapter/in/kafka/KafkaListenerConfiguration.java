package com.hospitalcare.emergency.triage.adapter.in.kafka;

import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseUseCase;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Activates the Kafka listeners when {@code spring.kafka.bootstrap-servers} is set. Messages that cannot be processed
 * are moved to a dead-letter topic (see ADR-0017).
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "spring.kafka", name = "bootstrap-servers")
public class KafkaListenerConfiguration {

    private static final String DEAD_LETTER_TOPIC = PatientArrivedListener.TOPIC + ".triage-dlt";
    private static final int PARTITION_CHOSEN_BY_KEY = -1;
    private static final long RETRY_INTERVAL_MS = 1_000;
    private static final long MAX_RETRIES = 3;

    @Bean
    PatientArrivedListener patientArrivedListener(OpenTriageCaseUseCase openTriageCase) {
        return new PatientArrivedListener(openTriageCase);
    }

    /** Retries transient failures. Invalid messages fail the same way every time, so they are not retried. */
    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (message, exception) -> new TopicPartition(DEAD_LETTER_TOPIC, PARTITION_CHOSEN_BY_KEY));
        DefaultErrorHandler errorHandler =
                new DefaultErrorHandler(recoverer, new FixedBackOff(RETRY_INTERVAL_MS, MAX_RETRIES));
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);
        return errorHandler;
    }

    @Bean
    NewTopic patientArrivedDeadLetterTopic() {
        return TopicBuilder.name(DEAD_LETTER_TOPIC).partitions(1).replicas(1).build();
    }
}
