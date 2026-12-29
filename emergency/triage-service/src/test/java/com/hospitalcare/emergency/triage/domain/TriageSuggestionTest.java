package com.hospitalcare.emergency.triage.domain;

import static com.hospitalcare.emergency.triage.domain.FlowchartCatalogue.CHEST_PAIN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TriageSuggestionTest {

    private static final Discriminator SEVERE_PAIN = new Discriminator("Severe pain", TriagePriority.VERY_URGENT);
    private static final Discriminator LOW_OXYGEN_SATURATION =
            new Discriminator("Low oxygen saturation", TriagePriority.URGENT);

    @Test
    void links_a_flowchart_to_the_discriminators_that_may_be_present() {
        TriageSuggestion suggestion = new TriageSuggestion(CHEST_PAIN, Set.of(SEVERE_PAIN));

        assertThat(suggestion.flowchart()).isEqualTo(CHEST_PAIN);
        assertThat(suggestion.discriminators()).containsExactly(SEVERE_PAIN);
    }

    @Test
    void accepts_a_flowchart_without_suggested_discriminators() {
        TriageSuggestion suggestion = new TriageSuggestion(CHEST_PAIN, Set.of());

        assertThat(suggestion.discriminators()).isEmpty();
    }

    @Test
    void rejects_a_discriminator_that_does_not_belong_to_the_flowchart() {
        Set<Discriminator> discriminators = Set.of(SEVERE_PAIN, LOW_OXYGEN_SATURATION);

        assertThatThrownBy(() -> new TriageSuggestion(CHEST_PAIN, discriminators))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Discriminator 'Low oxygen saturation' does not belong to flowchart 'Chest pain'");
    }

    @Test
    void rejects_a_suggestion_without_flowchart() {
        assertThatThrownBy(() -> new TriageSuggestion(null, Set.of(SEVERE_PAIN)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Suggested flowchart is required");
    }

    @Test
    void rejects_a_suggestion_with_missing_discriminators() {
        assertThatThrownBy(() -> new TriageSuggestion(CHEST_PAIN, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Suggested discriminators are required");
    }

    @Test
    void is_not_affected_by_later_changes_to_the_given_discriminators() {
        Set<Discriminator> discriminators = new HashSet<>(Set.of(SEVERE_PAIN));
        TriageSuggestion suggestion = new TriageSuggestion(CHEST_PAIN, discriminators);

        discriminators.clear();

        assertThat(suggestion.discriminators()).containsExactly(SEVERE_PAIN);
    }
}
