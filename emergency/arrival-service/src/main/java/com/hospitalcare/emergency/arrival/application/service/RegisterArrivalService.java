package com.hospitalcare.emergency.arrival.application.service;

import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalCommand;
import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalUseCase;
import com.hospitalcare.emergency.arrival.application.port.out.EncounterRepository;
import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;
import com.hospitalcare.emergency.arrival.domain.EncounterId;
import com.hospitalcare.emergency.arrival.domain.Patient;
import java.time.Clock;

/** Registers arrivals by creating the domain objects and storing the opened encounter. */
public class RegisterArrivalService implements RegisterArrivalUseCase {

    private final EncounterRepository encounters;
    private final Clock clock;

    public RegisterArrivalService(EncounterRepository encounters, Clock clock) {
        this.encounters = encounters;
        this.clock = clock;
    }

    @Override
    public EncounterId registerArrival(RegisterArrivalCommand command) {
        Patient patient = Patient.register(
                command.medicalRecordNumber(), command.givenName(), command.familyName(), command.birthDate(), clock);
        EmergencyEncounter encounter = EmergencyEncounter.open(patient, command.chiefComplaint(), clock);
        encounters.save(encounter);
        return encounter.id();
    }
}
