package com.hospitalcare.emergency.triage.domain;

import static com.hospitalcare.emergency.triage.domain.FlowchartCatalogue.CHEST_PAIN;
import static com.hospitalcare.emergency.triage.domain.FlowchartCatalogue.SHORTNESS_OF_BREATH;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class FlowchartCatalogueTest {

    @Test
    void contains_the_supported_presentations() {
        assertThat(FlowchartCatalogue.all())
                .extracting(PresentationFlowchart::name)
                .containsExactly("Chest pain", "Shortness of breath");
    }

    @ParameterizedTest
    @CsvSource({
        "Airway or breathing failure,       IMMEDIATE",
        "Signs of shock,                    IMMEDIATE",
        "Severe pain,                       VERY_URGENT",
        "Pain spreading to arm or jaw,      VERY_URGENT",
        "Moderate pain,                     URGENT",
        "Pain that worsens when breathing,  URGENT",
        "Mild pain,                         STANDARD"
    })
    void chest_pain_assigns_a_priority_to_each_sign(String sign, TriagePriority expectedPriority) {
        assertThat(priorityOf(CHEST_PAIN, sign)).isEqualTo(expectedPriority);
    }

    @ParameterizedTest
    @CsvSource({
        "Airway or breathing failure,       IMMEDIATE",
        "Signs of shock,                    IMMEDIATE",
        "Unable to speak full sentences,    VERY_URGENT",
        "Very low oxygen saturation,        VERY_URGENT",
        "Low oxygen saturation,             URGENT",
        "Fever with productive cough,       URGENT",
        "Mild breathlessness on exertion,   STANDARD"
    })
    void shortness_of_breath_assigns_a_priority_to_each_sign(String sign, TriagePriority expectedPriority) {
        assertThat(priorityOf(SHORTNESS_OF_BREATH, sign)).isEqualTo(expectedPriority);
    }

    @ParameterizedTest
    @MethodSource("allFlowcharts")
    void every_flowchart_checks_life_threatening_signs_first(PresentationFlowchart flowchart) {
        assertThat(flowchart.discriminators())
                .extracting(Discriminator::name)
                .startsWith("Airway or breathing failure", "Signs of shock");
    }

    private static List<PresentationFlowchart> allFlowcharts() {
        return FlowchartCatalogue.all();
    }

    private static TriagePriority priorityOf(PresentationFlowchart flowchart, String sign) {
        Discriminator discriminator = flowchart.discriminators().stream()
                .filter(candidate -> candidate.name().equals(sign))
                .findFirst()
                .orElseThrow(() -> new AssertionError("'%s' has no sign '%s'".formatted(flowchart.name(), sign)));
        return flowchart.evaluate(Set.of(discriminator)).priority();
    }
}
