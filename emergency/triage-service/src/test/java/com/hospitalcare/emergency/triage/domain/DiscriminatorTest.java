package com.hospitalcare.emergency.triage.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class DiscriminatorTest {

    @Test
    void links_a_clinical_sign_to_a_priority() {
        Discriminator discriminator = new Discriminator("Severe pain", TriagePriority.VERY_URGENT);

        assertThat(discriminator.name()).isEqualTo("Severe pain");
        assertThat(discriminator.priority()).isEqualTo(TriagePriority.VERY_URGENT);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejects_discriminator_without_name(String name) {
        assertThatThrownBy(() -> new Discriminator(name, TriagePriority.URGENT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Discriminator name is required");
    }

    @Test
    void rejects_discriminator_without_priority() {
        assertThatThrownBy(() -> new Discriminator("Severe pain", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Discriminator priority is required");
    }
}
