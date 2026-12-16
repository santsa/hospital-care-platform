package com.hospitalcare.emergency.arrival.adapter.out.fhir;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Activates the FHIR encounter store when {@code hospitalcare.fhir.base-url} is set. The hospital that provides the
 * encounters comes from {@code hospitalcare.fhir.organization.identifier} and {@code hospitalcare.fhir.organization.name}.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "hospitalcare.fhir", name = "base-url")
public class FhirAdapterConfiguration {

    @Bean
    FhirEncounterAdapter fhirEncounterAdapter(
            @Value("${hospitalcare.fhir.base-url}") String baseUrl,
            @Value("${hospitalcare.fhir.organization.identifier}") String hospitalIdentifier,
            @Value("${hospitalcare.fhir.organization.name}") String hospitalName) {
        HospitalOrganization hospital = new HospitalOrganization(hospitalIdentifier, hospitalName);
        return new FhirEncounterAdapter(new HapiFhirTransactionClient(baseUrl), new FhirArrivalMapper(hospital));
    }
}
