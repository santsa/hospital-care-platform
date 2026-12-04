package com.hospitalcare.emergency.arrival.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class EncounterIdTest {

    @Test
    void generates_a_different_identifier_each_time() {
        assertThat(EncounterId.generate()).isNotEqualTo(EncounterId.generate());
    }

    @Test
    void identifiers_with_the_same_value_are_equal() {
        UUID value = UUID.fromString("3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b");

        assertThat(new EncounterId(value)).isEqualTo(new EncounterId(value));
    }

    @Test
    void rejects_identifier_without_value() {
        assertThatThrownBy(() -> new EncounterId(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Encounter id value is required");
    }
}
