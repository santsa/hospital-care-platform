package com.hospitalcare.emergency.arrival.adapter.out.logging;

import com.hospitalcare.emergency.arrival.application.port.out.ArrivalEventPublisher;
import com.hospitalcare.emergency.arrival.domain.PatientArrived;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

/**
 * Writes arrival events to the log when no Kafka broker is configured ({@code spring.kafka.bootstrap-servers} is
 * empty), so the service runs without local infrastructure.
 */
@Component
@ConditionalOnExpression("'${spring.kafka.bootstrap-servers:}'.isEmpty()")
public class LoggingArrivalEventPublisher implements ArrivalEventPublisher {

    private static final Logger LOG = LoggerFactory.getLogger(LoggingArrivalEventPublisher.class);

    @Override
    public void publish(PatientArrived event) {
        LOG.info("PatientArrived encounterId={} arrivedAt={}", event.encounterId().value(), event.arrivedAt());
    }
}
