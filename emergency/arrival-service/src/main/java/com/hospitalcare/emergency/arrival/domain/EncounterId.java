package com.hospitalcare.emergency.arrival.domain;

import static com.hospitalcare.emergency.arrival.domain.DomainPreconditions.requirePresent;

import java.util.UUID;

/**
 * Identifier of an {@link EmergencyEncounter}. A value object: two identifiers are equal when their values are.
 *
 * @param value unique value of the identifier
 */
public record EncounterId(UUID value) {

    public EncounterId {
        requirePresent(value, "Encounter id value");
    }

    /** Generates a new random identifier. */
    public static EncounterId generate() {
        return new EncounterId(UUID.randomUUID());
    }
}
