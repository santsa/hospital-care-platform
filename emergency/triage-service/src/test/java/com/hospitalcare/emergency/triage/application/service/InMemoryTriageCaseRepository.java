package com.hospitalcare.emergency.triage.application.service;

import com.hospitalcare.emergency.triage.application.port.out.TriageCaseRepository;
import com.hospitalcare.emergency.triage.domain.EncounterId;
import com.hospitalcare.emergency.triage.domain.TriageCase;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** In-memory {@link TriageCaseRepository} for application service tests. Keeps every saved case, repeated or not. */
class InMemoryTriageCaseRepository implements TriageCaseRepository {

    private final List<TriageCase> cases = new ArrayList<>();

    @Override
    public void save(TriageCase triageCase) {
        cases.add(triageCase);
    }

    @Override
    public Optional<TriageCase> findByEncounterId(EncounterId encounterId) {
        return cases.stream().filter(triageCase -> triageCase.encounterId().equals(encounterId)).findFirst();
    }

    List<TriageCase> all() {
        return List.copyOf(cases);
    }
}
