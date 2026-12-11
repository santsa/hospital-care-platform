package com.hospitalcare.emergency.arrival.config;

import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalUseCase;
import com.hospitalcare.emergency.arrival.application.port.out.ArrivalEventPublisher;
import com.hospitalcare.emergency.arrival.application.port.out.EncounterRepository;
import com.hospitalcare.emergency.arrival.application.service.RegisterArrivalService;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the framework-free application services into the Spring context (see ADR-0009). */
@Configuration(proxyBeanMethods = false)
public class ArrivalServiceConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    RegisterArrivalUseCase registerArrivalUseCase(
            EncounterRepository encounterRepository, ArrivalEventPublisher arrivalEventPublisher, Clock clock) {
        return new RegisterArrivalService(encounterRepository, arrivalEventPublisher, clock);
    }
}
