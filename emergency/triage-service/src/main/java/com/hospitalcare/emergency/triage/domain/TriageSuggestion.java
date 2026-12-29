package com.hospitalcare.emergency.triage.domain;

import static com.hospitalcare.emergency.triage.domain.DomainPreconditions.requirePresent;

import java.util.Set;

/**
 * Flowchart that fits the patient's complaint and the discriminators that seem to be present. It carries no
 * priority: the flowchart computes it.
 *
 * @param flowchart      flowchart that fits the complaint
 * @param discriminators discriminators of that flowchart; empty when none was recognized
 */
public record TriageSuggestion(PresentationFlowchart flowchart, Set<Discriminator> discriminators) {

    /**
     * @throws IllegalArgumentException if a value is missing or a discriminator does not belong to the flowchart
     */
    public TriageSuggestion {
        requirePresent(flowchart, "Suggested flowchart");
        if (discriminators == null) {
            throw new IllegalArgumentException("Suggested discriminators are required");
        }
        discriminators = Set.copyOf(discriminators);
        flowchart.requireKnown(discriminators);
    }

    /** Applies the rules of the flowchart to the suggested discriminators. */
    public TriageOutcome evaluate() {
        return flowchart.evaluate(discriminators);
    }
}
