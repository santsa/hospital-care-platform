package com.hospitalcare.emergency.triage.application.service;

import com.hospitalcare.emergency.triage.application.port.in.AssessTriageCaseUseCase;
import com.hospitalcare.emergency.triage.application.port.in.TriageCaseNotFoundException;
import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisor;
import com.hospitalcare.emergency.triage.application.port.out.TriageCaseRepository;
import com.hospitalcare.emergency.triage.domain.EncounterId;
import com.hospitalcare.emergency.triage.domain.FlowchartCatalogue;
import com.hospitalcare.emergency.triage.domain.TriageCase;
import com.hospitalcare.emergency.triage.domain.TriageOutcome;
import com.hospitalcare.emergency.triage.domain.TriageSuggestion;
import java.util.Optional;
import java.util.UUID;

/** Assesses cases with the discriminators chosen by the advisor; the flowchart rules set the priority. */
public class AssessTriageCaseService implements AssessTriageCaseUseCase {

    private final TriageCaseRepository cases;
    private final TriageAdvisor advisor;

    public AssessTriageCaseService(TriageCaseRepository cases, TriageAdvisor advisor) {
        this.cases = cases;
        this.advisor = advisor;
    }

    @Override
    public Optional<TriageOutcome> assess(UUID encounterId) {
        TriageCase triageCase = cases.findByEncounterId(new EncounterId(encounterId))
                .orElseThrow(() -> new TriageCaseNotFoundException(encounterId));
        return advisor.suggest(triageCase.chiefComplaint(), FlowchartCatalogue.all())
                .map(TriageSuggestion::evaluate)
                .filter(outcome -> outcome.decidingDiscriminator().isPresent());
    }
}
