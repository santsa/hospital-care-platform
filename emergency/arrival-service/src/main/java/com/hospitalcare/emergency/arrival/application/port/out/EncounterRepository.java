package com.hospitalcare.emergency.arrival.application.port.out;

import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;

/** Stores emergency encounters. */
public interface EncounterRepository {

    void save(EmergencyEncounter encounter);
}
