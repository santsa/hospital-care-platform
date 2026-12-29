package com.hospitalcare.emergency.triage.application.port.in;

import com.hospitalcare.emergency.triage.domain.TriageOutcome;
import java.util.Optional;
import java.util.UUID;

/** Assesses an open triage case to find its priority. */
public interface AssessTriageCaseUseCase {

    /**
     * @param encounterId encounter whose triage case is assessed
     * @return the outcome, or empty when no discriminator is recognized
     * @throws TriageCaseNotFoundException if the encounter has no triage case
     */
    Optional<TriageOutcome> assess(UUID encounterId);
}
