package com.hospitalcare.emergency.triage.domain;

import static com.hospitalcare.emergency.triage.domain.TriagePriority.IMMEDIATE;
import static com.hospitalcare.emergency.triage.domain.TriagePriority.NON_URGENT;
import static com.hospitalcare.emergency.triage.domain.TriagePriority.STANDARD;
import static com.hospitalcare.emergency.triage.domain.TriagePriority.URGENT;
import static com.hospitalcare.emergency.triage.domain.TriagePriority.VERY_URGENT;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class TriagePriorityTest {

    @Test
    void has_five_priorities_from_most_to_least_urgent() {
        assertThat(TriagePriority.values())
                .containsExactly(IMMEDIATE, VERY_URGENT, URGENT, STANDARD, NON_URGENT);
    }

    @ParameterizedTest
    @CsvSource({
        "IMMEDIATE,   1",
        "VERY_URGENT, 2",
        "URGENT,      3",
        "STANDARD,    4",
        "NON_URGENT,  5"
    })
    void has_a_level_from_one_to_five(TriagePriority priority, int expectedLevel) {
        assertThat(priority.level()).isEqualTo(expectedLevel);
    }

    @ParameterizedTest
    @CsvSource({
        "IMMEDIATE,   RED",
        "VERY_URGENT, ORANGE",
        "URGENT,      YELLOW",
        "STANDARD,    GREEN",
        "NON_URGENT,  BLUE"
    })
    void is_identified_by_a_colour(TriagePriority priority, TriageColour expectedColour) {
        assertThat(priority.colour()).isEqualTo(expectedColour);
    }

    @ParameterizedTest
    @CsvSource({
        "IMMEDIATE,   0",
        "VERY_URGENT, 10",
        "URGENT,      60",
        "STANDARD,    120",
        "NON_URGENT,  240"
    })
    void has_a_maximum_waiting_time(TriagePriority priority, long expectedMinutes) {
        assertThat(priority.maximumWaitingTime()).isEqualTo(Duration.ofMinutes(expectedMinutes));
    }

    @Test
    void is_more_urgent_than_a_priority_with_a_higher_level() {
        assertThat(VERY_URGENT.isMoreUrgentThan(URGENT)).isTrue();
    }

    @Test
    void is_not_more_urgent_than_a_priority_with_a_lower_level() {
        assertThat(URGENT.isMoreUrgentThan(VERY_URGENT)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(TriagePriority.class)
    void is_not_more_urgent_than_itself(TriagePriority priority) {
        assertThat(priority.isMoreUrgentThan(priority)).isFalse();
    }
}
