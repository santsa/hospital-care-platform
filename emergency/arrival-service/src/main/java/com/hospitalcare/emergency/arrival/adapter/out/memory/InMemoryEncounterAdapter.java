package com.hospitalcare.emergency.arrival.adapter.out.memory;

import com.hospitalcare.emergency.arrival.application.port.out.EncounterRepository;
import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;
import com.hospitalcare.emergency.arrival.domain.EncounterId;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

/**
 * Stores encounters in memory when no FHIR server is configured ({@code hospitalcare.fhir.base-url} is empty).
 * Data is lost when the service stops.
 */
@Component
@ConditionalOnExpression("'${hospitalcare.fhir.base-url:}'.isEmpty()")
public class InMemoryEncounterAdapter implements EncounterRepository {

    private final Map<EncounterId, EmergencyEncounter> encounters = new ConcurrentHashMap<>();

    @Override
    public void save(EmergencyEncounter encounter) {
        encounters.put(encounter.id(), encounter);
    }

    public Optional<EmergencyEncounter> findById(EncounterId id) {
        return Optional.ofNullable(encounters.get(id));
    }
}
