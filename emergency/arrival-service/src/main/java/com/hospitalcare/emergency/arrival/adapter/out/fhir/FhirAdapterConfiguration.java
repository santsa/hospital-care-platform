package com.hospitalcare.emergency.arrival.adapter.out.fhir;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Activates the FHIR encounter store when {@code hospitalcare.fhir.base-url} is set. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "hospitalcare.fhir", name = "base-url")
public class FhirAdapterConfiguration {

    @Bean
    FhirEncounterAdapter fhirEncounterAdapter(@Value("${hospitalcare.fhir.base-url}") String baseUrl) {
        return new FhirEncounterAdapter(new HapiFhirTransactionClient(baseUrl), new FhirArrivalMapper());
    }
}
