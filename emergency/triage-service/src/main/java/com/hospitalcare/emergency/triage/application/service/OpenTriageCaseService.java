package com.hospitalcare.emergency.triage.application.service;

import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseCommand;
import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseUseCase;
import com.hospitalcare.emergency.triage.application.port.out.TriageCaseRepository;
import com.hospitalcare.emergency.triage.domain.EncounterId;
import com.hospitalcare.emergency.triage.domain.TriageCase;

/** Opens triage cases, ignoring arrivals whose encounter already has one. */
public class OpenTriageCaseService implements OpenTriageCaseUseCase {

    private final TriageCaseRepository cases;

    public OpenTriageCaseService(TriageCaseRepository cases) {
        this.cases = cases;
    }

    @Override
    public void openTriageCase(OpenTriageCaseCommand command) {
        TriageCase triageCase = TriageCase.open(
                new EncounterId(command.encounterId()),
                command.medicalRecordNumber(),
                command.chiefComplaint(),
                command.arrivedAt());
        if (cases.findByEncounterId(triageCase.encounterId()).isEmpty()) {
            cases.save(triageCase);
        }
    }
}
