package com.hospitalcare.emergency.arrival.application.port.out;

import com.hospitalcare.emergency.arrival.domain.PatientArrived;

/** Notifies other services that a patient has arrived. */
public interface ArrivalEventPublisher {

    void publish(PatientArrived event);
}
