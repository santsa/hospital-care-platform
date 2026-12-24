package com.hospitalcare.emergency.triage.application.port.out;

import com.hospitalcare.emergency.triage.domain.EncounterId;
import com.hospitalcare.emergency.triage.domain.TriageCase;
import java.util.Optional;

/** Stores triage cases. */
public interface TriageCaseRepository {

    void save(TriageCase triageCase);

    Optional<TriageCase> findByEncounterId(EncounterId encounterId);
}
