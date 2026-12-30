package com.hospitalcare.emergency.triage.adapter.out.ai;

import com.hospitalcare.emergency.triage.domain.Discriminator;
import com.hospitalcare.emergency.triage.domain.PresentationFlowchart;
import com.hospitalcare.emergency.triage.domain.TriageSuggestion;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Answer requested from the model, as JSON.
 *
 * @param flowchart      name of the chosen flowchart; {@value TriageAnswerConverter#NO_FLOWCHART} when none fits
 * @param discriminators names of the discriminators mentioned in the complaint
 */
record TriageAnswer(String flowchart, List<String> discriminators) {

    /**
     * Looks up the names in the flowcharts offered to the model.
     *
     * @throws IllegalArgumentException if a name is unknown or the discriminators are missing
     */
    Optional<TriageSuggestion> toSuggestion(List<PresentationFlowchart> flowcharts) {
        if (discriminators == null) {
            throw new IllegalArgumentException("Discriminators are missing");
        }
        if (TriageAnswerConverter.NO_FLOWCHART.equals(flowchart) && discriminators.isEmpty()) {
            return Optional.empty();
        }
        PresentationFlowchart chosen = flowcharts.stream()
                .filter(candidate -> candidate.name().equals(flowchart))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown flowchart"));
        return Optional.of(new TriageSuggestion(chosen, discriminators.stream()
                .map(name -> discriminatorOf(chosen, name))
                .collect(Collectors.toUnmodifiableSet())));
    }

    private static Discriminator discriminatorOf(PresentationFlowchart flowchart, String name) {
        return flowchart.discriminators().stream()
                .filter(candidate -> candidate.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown discriminator"));
    }
}
