package com.hospitalcare.emergency.arrival.adapter.out.kafka;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

/** Activates the Kafka event publisher when {@code spring.kafka.bootstrap-servers} is set. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "spring.kafka", name = "bootstrap-servers")
public class KafkaAdapterConfiguration {

    @Bean
    KafkaArrivalEventPublisher kafkaArrivalEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        return new KafkaArrivalEventPublisher(kafkaTemplate);
    }
}
