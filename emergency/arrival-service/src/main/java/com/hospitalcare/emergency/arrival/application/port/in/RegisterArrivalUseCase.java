package com.hospitalcare.emergency.arrival.application.port.in;

import com.hospitalcare.emergency.arrival.domain.EncounterId;

/** Registers the arrival of a patient at the emergency department. */
public interface RegisterArrivalUseCase {

    /**
     * Registers the patient and opens an emergency encounter.
     *
     * @param command arrival data
     * @return identifier of the opened encounter
     * @throws IllegalArgumentException if the arrival data violates a domain invariant
     */
    EncounterId registerArrival(RegisterArrivalCommand command);
}
