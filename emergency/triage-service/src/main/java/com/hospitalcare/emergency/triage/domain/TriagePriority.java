package com.hospitalcare.emergency.triage.domain;

import java.time.Duration;

/** Manchester triage priorities, declared from most to least urgent. */
public enum TriagePriority {
    IMMEDIATE(1, TriageColour.RED, Duration.ZERO),
    VERY_URGENT(2, TriageColour.ORANGE, Duration.ofMinutes(10)),
    URGENT(3, TriageColour.YELLOW, Duration.ofMinutes(60)),
    STANDARD(4, TriageColour.GREEN, Duration.ofMinutes(120)),
    NON_URGENT(5, TriageColour.BLUE, Duration.ofMinutes(240));

    private final int level;
    private final TriageColour colour;
    private final Duration maximumWaitingTime;

    TriagePriority(int level, TriageColour colour, Duration maximumWaitingTime) {
        this.level = level;
        this.colour = colour;
        this.maximumWaitingTime = maximumWaitingTime;
    }

    /** Level from 1 (most urgent) to 5 (least urgent). */
    public int level() {
        return level;
    }

    public TriageColour colour() {
        return colour;
    }

    /** Longest time the patient should wait before being seen by a physician. */
    public Duration maximumWaitingTime() {
        return maximumWaitingTime;
    }

    /** A lower level means a more urgent priority. */
    public boolean isMoreUrgentThan(TriagePriority other) {
        return level < other.level;
    }
}
