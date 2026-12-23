package com.hospitalcare.emergency.triage.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class PresentationFlowchartTest {

    private static final Discriminator AIRWAY_COMPROMISE =
            new Discriminator("Airway compromise", TriagePriority.IMMEDIATE);
    private static final Discriminator SEVERE_PAIN = new Discriminator("Severe pain", TriagePriority.VERY_URGENT);
    private static final Discriminator MODERATE_PAIN = new Discriminator("Moderate pain", TriagePriority.URGENT);
    private static final Discriminator PERSISTENT_VOMITING =
            new Discriminator("Persistent vomiting", TriagePriority.URGENT);
    private static final Discriminator RECENT_ONSET = new Discriminator("Recent onset", TriagePriority.STANDARD);

    /** Declared out of order on purpose: the evaluation order depends on the priorities. */
    private static final PresentationFlowchart FLOWCHART = PresentationFlowchart.define(
            "Sample presentation",
            List.of(RECENT_ONSET, MODERATE_PAIN, PERSISTENT_VOMITING, AIRWAY_COMPROMISE, SEVERE_PAIN));

    @Test
    void is_named_after_the_presenting_complaint() {
        assertThat(FLOWCHART.name()).isEqualTo("Sample presentation");
    }

    @Test
    void assigns_the_priority_of_the_discriminator_present() {
        TriageOutcome outcome = FLOWCHART.evaluate(Set.of(MODERATE_PAIN));

        assertThat(outcome.priority()).isEqualTo(TriagePriority.URGENT);
        assertThat(outcome.decidingDiscriminator()).contains(MODERATE_PAIN);
    }

    @Test
    void most_urgent_discriminator_decides_when_several_are_present() {
        TriageOutcome outcome = FLOWCHART.evaluate(Set.of(RECENT_ONSET, SEVERE_PAIN, MODERATE_PAIN));

        assertThat(outcome.priority()).isEqualTo(TriagePriority.VERY_URGENT);
        assertThat(outcome.decidingDiscriminator()).contains(SEVERE_PAIN);
    }

    @Test
    void first_declared_discriminator_decides_between_equal_priorities() {
        TriageOutcome outcome = FLOWCHART.evaluate(Set.of(PERSISTENT_VOMITING, MODERATE_PAIN));

        assertThat(outcome.decidingDiscriminator()).contains(MODERATE_PAIN);
    }

    @Test
    void assigns_non_urgent_when_no_discriminator_is_present() {
        TriageOutcome outcome = FLOWCHART.evaluate(Set.of());

        assertThat(outcome.priority()).isEqualTo(TriagePriority.NON_URGENT);
        assertThat(outcome.decidingDiscriminator()).isEmpty();
    }

    @Test
    void rejects_a_discriminator_that_does_not_belong_to_the_flowchart() {
        Discriminator unknown = new Discriminator("Unknown sign", TriagePriority.STANDARD);

        assertThatThrownBy(() -> FLOWCHART.evaluate(Set.of(SEVERE_PAIN, unknown)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Discriminator 'Unknown sign' does not belong to flowchart 'Sample presentation'");
    }

    @Test
    void lists_discriminators_from_most_to_least_urgent() {
        assertThat(FLOWCHART.discriminators())
                .containsExactly(AIRWAY_COMPROMISE, SEVERE_PAIN, MODERATE_PAIN, PERSISTENT_VOMITING, RECENT_ONSET);
    }

    @Test
    void is_not_affected_by_later_changes_to_the_source_list() {
        List<Discriminator> source = new ArrayList<>(List.of(SEVERE_PAIN));
        PresentationFlowchart flowchart = PresentationFlowchart.define("Sample presentation", source);

        source.add(RECENT_ONSET);

        assertThat(flowchart.discriminators()).containsExactly(SEVERE_PAIN);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejects_flowchart_without_name(String name) {
        assertThatThrownBy(() -> PresentationFlowchart.define(name, List.of(SEVERE_PAIN)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Flowchart name is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rejects_flowchart_without_discriminators(List<Discriminator> discriminators) {
        assertThatThrownBy(() -> PresentationFlowchart.define("Sample presentation", discriminators))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Flowchart discriminators are required");
    }

    @Test
    void rejects_flowchart_with_repeated_discriminator_names() {
        Discriminator repeated = new Discriminator("Severe pain", TriagePriority.URGENT);

        assertThatThrownBy(() -> PresentationFlowchart.define("Sample presentation", List.of(SEVERE_PAIN, repeated)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Flowchart discriminator 'Severe pain' is repeated");
    }
}
