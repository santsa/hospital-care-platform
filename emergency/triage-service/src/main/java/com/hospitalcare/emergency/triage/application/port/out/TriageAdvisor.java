package com.hospitalcare.emergency.triage.application.port.out;

import com.hospitalcare.emergency.triage.domain.PresentationFlowchart;
import com.hospitalcare.emergency.triage.domain.TriageSuggestion;
import java.util.List;
import java.util.Optional;

/** Interprets a free-text chief complaint in terms of the triage flowcharts. */
public interface TriageAdvisor {

    /**
     * Chooses the flowchart that fits the complaint and the discriminators it mentions.
     *
     * @param chiefComplaint reason for the visit as reported on arrival; the only patient data the advisor receives
     * @param flowcharts     flowcharts to choose from
     * @return the suggestion, or empty when no flowchart fits
     * @throws TriageAdvisorException if the advisor gives an answer that cannot be used
     */
    Optional<TriageSuggestion> suggest(String chiefComplaint, List<PresentationFlowchart> flowcharts);
}
