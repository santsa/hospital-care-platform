package com.hospitalcare.emergency.triage.domain;

import static com.hospitalcare.emergency.triage.domain.DomainPreconditions.requirePresent;

import java.util.UUID;

/**
 * Identifier of the emergency encounter being triaged. It is assigned on arrival, so triage never generates one.
 *
 * @param value unique value of the identifier
 */
public record EncounterId(UUID value) {

    public EncounterId {
        requirePresent(value, "Encounter id value");
    }
}
