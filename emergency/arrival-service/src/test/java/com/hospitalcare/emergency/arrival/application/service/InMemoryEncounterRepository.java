package com.hospitalcare.emergency.arrival.application.service;

import com.hospitalcare.emergency.arrival.application.port.out.EncounterRepository;
import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;
import com.hospitalcare.emergency.arrival.domain.EncounterId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** In-memory {@link EncounterRepository} for application service tests. */
class InMemoryEncounterRepository implements EncounterRepository {

    private final List<EmergencyEncounter> encounters = new ArrayList<>();

    @Override
    public void save(EmergencyEncounter encounter) {
        encounters.add(encounter);
    }

    Optional<EmergencyEncounter> findById(EncounterId id) {
        return encounters.stream().filter(encounter -> encounter.id().equals(id)).findFirst();
    }

    List<EmergencyEncounter> all() {
        return List.copyOf(encounters);
    }
}
