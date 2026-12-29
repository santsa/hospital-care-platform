package com.hospitalcare.emergency.triage.domain;

import static com.hospitalcare.emergency.triage.domain.DomainPreconditions.requireText;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manchester flowchart for one presenting complaint. Its discriminators are evaluated from most to least urgent,
 * and the first one present sets the priority.
 */
public final class PresentationFlowchart {

    private final String name;
    private final List<Discriminator> discriminators;

    private PresentationFlowchart(String name, List<Discriminator> discriminators) {
        this.name = name;
        this.discriminators = discriminators;
    }

    /**
     * Defines a flowchart. Discriminators may be given in any order; those with equal priority keep the given order.
     *
     * @throws IllegalArgumentException if the name or the discriminators are missing, or a name is repeated
     */
    public static PresentationFlowchart define(String name, List<Discriminator> discriminators) {
        requireText(name, "Flowchart name");
        requireDiscriminators(discriminators);
        return new PresentationFlowchart(name, fromMostToLeastUrgent(discriminators));
    }

    /**
     * Evaluates the discriminators presented by the patient.
     *
     * @throws IllegalArgumentException if any of them does not belong to this flowchart
     */
    public TriageOutcome evaluate(Set<Discriminator> presentDiscriminators) {
        requireKnown(presentDiscriminators);
        return new TriageOutcome(discriminators.stream()
                .filter(presentDiscriminators::contains)
                .findFirst());
    }

    public String name() {
        return name;
    }

    /** Discriminators from most to least urgent. */
    public List<Discriminator> discriminators() {
        return discriminators;
    }

    void requireKnown(Set<Discriminator> candidates) {
        candidates.forEach(this::requireKnown);
    }

    private void requireKnown(Discriminator discriminator) {
        if (!discriminators.contains(discriminator)) {
            throw new IllegalArgumentException("Discriminator '%s' does not belong to flowchart '%s'"
                    .formatted(discriminator.name(), name));
        }
    }

    private static void requireDiscriminators(List<Discriminator> discriminators) {
        if (discriminators == null || discriminators.isEmpty()) {
            throw new IllegalArgumentException("Flowchart discriminators are required");
        }
        Set<String> names = new HashSet<>();
        for (Discriminator discriminator : discriminators) {
            if (!names.add(discriminator.name())) {
                throw new IllegalArgumentException(
                        "Flowchart discriminator '%s' is repeated".formatted(discriminator.name()));
            }
        }
    }

    private static List<Discriminator> fromMostToLeastUrgent(List<Discriminator> discriminators) {
        return discriminators.stream()
                .sorted(Comparator.comparingInt(discriminator -> discriminator.priority().level()))
                .toList();
    }
}
