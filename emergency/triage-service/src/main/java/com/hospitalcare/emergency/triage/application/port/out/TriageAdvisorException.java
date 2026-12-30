package com.hospitalcare.emergency.triage.application.port.out;

/** Thrown when a {@link TriageAdvisor} gives an answer that cannot be used. */
public class TriageAdvisorException extends RuntimeException {

    public TriageAdvisorException(String message) {
        super(message);
    }
}
