package com.hospitalcare.emergency.triage.config;

import com.hospitalcare.emergency.triage.application.port.in.AssessTriageCaseUseCase;
import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseUseCase;
import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisor;
import com.hospitalcare.emergency.triage.application.port.out.TriageCaseRepository;
import com.hospitalcare.emergency.triage.application.service.AssessTriageCaseService;
import com.hospitalcare.emergency.triage.application.service.OpenTriageCaseService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the framework-free application services into the Spring context (see ADR-0009). */
@Configuration(proxyBeanMethods = false)
public class TriageServiceConfiguration {

    @Bean
    OpenTriageCaseUseCase openTriageCaseUseCase(TriageCaseRepository triageCaseRepository) {
        return new OpenTriageCaseService(triageCaseRepository);
    }

    @Bean
    AssessTriageCaseUseCase assessTriageCaseUseCase(
            TriageCaseRepository triageCaseRepository, TriageAdvisor triageAdvisor) {
        return new AssessTriageCaseService(triageCaseRepository, triageAdvisor);
    }
}
