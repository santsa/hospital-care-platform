package com.hospitalcare.emergency.triage.application.service;

import com.hospitalcare.emergency.triage.application.port.out.TriageAdvisor;
import com.hospitalcare.emergency.triage.domain.PresentationFlowchart;
import com.hospitalcare.emergency.triage.domain.TriageSuggestion;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** {@link TriageAdvisor} for application service tests. Returns a fixed answer and records what it was asked. */
class StubTriageAdvisor implements TriageAdvisor {

    private final List<String> chiefComplaints = new ArrayList<>();
    private final List<PresentationFlowchart> offeredFlowcharts = new ArrayList<>();
    private Optional<TriageSuggestion> answer = Optional.empty();

    void willSuggest(TriageSuggestion suggestion) {
        answer = Optional.of(suggestion);
    }

    @Override
    public Optional<TriageSuggestion> suggest(String chiefComplaint, List<PresentationFlowchart> flowcharts) {
        chiefComplaints.add(chiefComplaint);
        offeredFlowcharts.addAll(flowcharts);
        return answer;
    }

    List<String> chiefComplaints() {
        return List.copyOf(chiefComplaints);
    }

    List<PresentationFlowchart> offeredFlowcharts() {
        return List.copyOf(offeredFlowcharts);
    }
}
