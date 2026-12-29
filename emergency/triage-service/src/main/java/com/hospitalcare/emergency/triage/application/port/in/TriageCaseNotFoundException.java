package com.hospitalcare.emergency.triage.application.port.in;

import java.util.UUID;

/** Thrown when an encounter has no triage case. */
public class TriageCaseNotFoundException extends RuntimeException {

    public TriageCaseNotFoundException(UUID encounterId) {
        super("No triage case for encounter " + encounterId);
    }
}
