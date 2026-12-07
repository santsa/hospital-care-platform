package com.hospitalcare.emergency.arrival.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.arrival.adapter.out.fhir.FhirEncounterAdapter;
import com.hospitalcare.emergency.arrival.application.port.out.EncounterRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "hospitalcare.fhir.base-url=http://localhost:8090/fhir")
class EncounterStoreConfigurationTest {

    @Autowired
    private EncounterRepository encounterRepository;

    @Test
    void stores_encounters_in_fhir_when_a_fhir_server_is_configured() {
        assertThat(encounterRepository).isInstanceOf(FhirEncounterAdapter.class);
    }
}
