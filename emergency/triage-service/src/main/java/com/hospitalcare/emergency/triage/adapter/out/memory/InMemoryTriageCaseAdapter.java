package com.hospitalcare.emergency.triage.adapter.out.memory;

import com.hospitalcare.emergency.triage.application.port.out.TriageCaseRepository;
import com.hospitalcare.emergency.triage.domain.EncounterId;
import com.hospitalcare.emergency.triage.domain.TriageCase;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Stores triage cases in memory. Data is lost when the service stops. */
@Component
public class InMemoryTriageCaseAdapter implements TriageCaseRepository {

    private final Map<EncounterId, TriageCase> cases = new ConcurrentHashMap<>();

    @Override
    public void save(TriageCase triageCase) {
        cases.put(triageCase.encounterId(), triageCase);
    }

    @Override
    public Optional<TriageCase> findByEncounterId(EncounterId encounterId) {
        return Optional.ofNullable(cases.get(encounterId));
    }
}
