package com.hospitalcare.emergency.triage.domain;

import static com.hospitalcare.emergency.triage.domain.DomainPreconditions.requirePresent;
import static com.hospitalcare.emergency.triage.domain.DomainPreconditions.requireText;

/**
 * Clinical sign that sets a triage priority when the patient presents it.
 *
 * @param name     clinical name of the sign
 * @param priority priority assigned when the sign is present
 */
public record Discriminator(String name, TriagePriority priority) {

    public Discriminator {
        requireText(name, "Discriminator name");
        requirePresent(priority, "Discriminator priority");
    }
}
