package com.hospitalcare.emergency.arrival.adapter.out.fhir;

import com.hospitalcare.emergency.arrival.application.port.out.EncounterRepository;
import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;
import java.util.UUID;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Bundle.HTTPVerb;
import org.hl7.fhir.r4.model.Encounter;

/**
 * Stores emergency encounters on a FHIR R4 server (see ADR-0010).
 *
 * <p>The patient and the encounter are sent in a single transaction. The patient is created only if no patient
 * with the same medical record number exists, and the encounter references it.
 */
public class FhirEncounterAdapter implements EncounterRepository {

    private final FhirTransactionClient fhirClient;
    private final FhirArrivalMapper mapper;

    FhirEncounterAdapter(FhirTransactionClient fhirClient, FhirArrivalMapper mapper) {
        this.fhirClient = fhirClient;
        this.mapper = mapper;
    }

    @Override
    public void save(EmergencyEncounter encounter) {
        String patientUrl = "urn:uuid:" + UUID.randomUUID();
        org.hl7.fhir.r4.model.Patient patient = mapper.toFhirPatient(encounter.patient());
        Encounter fhirEncounter = mapper.toFhirEncounter(encounter, patientUrl);

        Bundle transaction = new Bundle().setType(Bundle.BundleType.TRANSACTION);
        transaction.addEntry()
                .setFullUrl(patientUrl)
                .setResource(patient)
                .getRequest()
                .setMethod(HTTPVerb.POST)
                .setUrl("Patient")
                .setIfNoneExist("identifier=" + FhirArrivalMapper.MEDICAL_RECORD_NUMBER_SYSTEM
                        + "|" + encounter.patient().medicalRecordNumber());
        transaction.addEntry()
                .setResource(fhirEncounter)
                .getRequest()
                .setMethod(HTTPVerb.POST)
                .setUrl("Encounter");

        fhirClient.transaction(transaction);
    }
}
