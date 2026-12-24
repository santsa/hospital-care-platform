package com.hospitalcare.emergency.triage.application.port.in;

/** Opens the triage case of a patient who has arrived at the emergency department. */
public interface OpenTriageCaseUseCase {

    /**
     * Opens a triage case. Idempotent: if the encounter already has a case, it is left unchanged.
     *
     * @param command arrival data
     * @throws IllegalArgumentException if the arrival data violates a domain invariant
     */
    void openTriageCase(OpenTriageCaseCommand command);
}
