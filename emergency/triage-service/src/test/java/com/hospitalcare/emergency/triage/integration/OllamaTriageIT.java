package com.hospitalcare.emergency.triage.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisor;
import com.hospitalcare.emergency.triage.domain.FlowchartCatalogue;
import com.hospitalcare.emergency.triage.domain.TriageColour;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Triage of synthetic complaints by a real model. Runs only when {@code OLLAMA_API_KEY} is set, because it needs an
 * Ollama account and network access. It does not need Docker.
 */
@SpringBootTest
@ActiveProfiles("ollama")
@EnabledIfEnvironmentVariable(named = "OLLAMA_API_KEY", matches = ".+")
class OllamaTriageIT {

    @Autowired
    private TriageAdvisor triageAdvisor;

    @ParameterizedTest
    @CsvSource({
            "Severe chest pain since this morning, ORANGE",
            "Mild chest pain after exercise, GREEN",
            "Dolor fuerte en el pecho que baja por el brazo izquierdo, ORANGE"
    })
    void a_real_model_leads_to_the_expected_colour(String chiefComplaint, TriageColour expected) {
        assertThat(triageAdvisor.suggest(chiefComplaint, FlowchartCatalogue.all()))
                .hasValueSatisfying(suggestion ->
                        assertThat(suggestion.evaluate().priority().colour()).isEqualTo(expected));
    }

    @Test
    void a_real_model_finds_no_flowchart_for_an_injury() {
        assertThat(triageAdvisor.suggest("Twisted ankle playing football", FlowchartCatalogue.all())).isEmpty();
    }
}
