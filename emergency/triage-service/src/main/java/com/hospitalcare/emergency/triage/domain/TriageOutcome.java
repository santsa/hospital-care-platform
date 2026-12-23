package com.hospitalcare.emergency.triage.domain;

import java.util.Optional;

/**
 * Result of evaluating a {@link PresentationFlowchart}. The priority is derived from the deciding discriminator,
 * so the two can never contradict each other.
 *
 * @param decidingDiscriminator discriminator that set the priority; empty when none was present
 */
public record TriageOutcome(Optional<Discriminator> decidingDiscriminator) {

    /** Priority of the deciding discriminator, or {@link TriagePriority#NON_URGENT} when there is none. */
    public TriagePriority priority() {
        return decidingDiscriminator.map(Discriminator::priority).orElse(TriagePriority.NON_URGENT);
    }
}
