package com.hospitalcare.emergency.arrival.application.service;

import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalCommand;
import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalUseCase;
import com.hospitalcare.emergency.arrival.application.port.out.ArrivalEventPublisher;
import com.hospitalcare.emergency.arrival.application.port.out.EncounterRepository;
import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;
import com.hospitalcare.emergency.arrival.domain.EncounterId;
import com.hospitalcare.emergency.arrival.domain.Patient;
import com.hospitalcare.emergency.arrival.domain.PatientArrived;
import java.time.Clock;

/** Registers arrivals: creates the domain objects, stores the opened encounter and publishes {@link PatientArrived}. */
public class RegisterArrivalService implements RegisterArrivalUseCase {

    private final EncounterRepository encounters;
    private final ArrivalEventPublisher events;
    private final Clock clock;

    public RegisterArrivalService(EncounterRepository encounters, ArrivalEventPublisher events, Clock clock) {
        this.encounters = encounters;
        this.events = events;
        this.clock = clock;
    }

    @Override
    public EncounterId registerArrival(RegisterArrivalCommand command) {
        Patient patient = Patient.register(
                command.medicalRecordNumber(), command.givenName(), command.familyName(), command.birthDate(), clock);
        EmergencyEncounter encounter = EmergencyEncounter.open(patient, command.chiefComplaint(), clock);
        encounters.save(encounter);
        events.publish(PatientArrived.of(encounter));
        return encounter.id();
    }
}
