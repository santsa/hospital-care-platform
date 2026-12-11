package com.hospitalcare.emergency.arrival.adapter.out.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * Activates the Kafka event publisher when {@code spring.kafka.bootstrap-servers} is set, and declares its topic so
 * that it is created at startup on brokers that do not create topics automatically.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "spring.kafka", name = "bootstrap-servers")
public class KafkaAdapterConfiguration {

    @Bean
    KafkaArrivalEventPublisher kafkaArrivalEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        return new KafkaArrivalEventPublisher(kafkaTemplate);
    }

    @Bean
    NewTopic patientArrivedTopic() {
        return TopicBuilder.name(KafkaArrivalEventPublisher.TOPIC).partitions(3).replicas(1).build();
    }
}
