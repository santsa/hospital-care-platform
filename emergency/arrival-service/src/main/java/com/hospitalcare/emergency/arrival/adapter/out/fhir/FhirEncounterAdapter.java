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
 * <p>The hospital, the patient and the encounter are sent in a single transaction (see ADR-0012). The hospital and
 * the patient are created only if no resource with the same identifier exists, and the encounter references both.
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
        String organizationUrl = "urn:uuid:" + UUID.randomUUID();
        String patientUrl = "urn:uuid:" + UUID.randomUUID();
        org.hl7.fhir.r4.model.Patient patient = mapper.toFhirPatient(encounter.patient());
        Encounter fhirEncounter = mapper.toFhirEncounter(encounter, patientUrl, organizationUrl);

        Bundle transaction = new Bundle().setType(Bundle.BundleType.TRANSACTION);
        transaction.addEntry()
                .setFullUrl(organizationUrl)
                .setResource(mapper.toFhirOrganization())
                .getRequest()
                .setMethod(HTTPVerb.POST)
                .setUrl("Organization")
                .setIfNoneExist("identifier=" + FhirArrivalMapper.ORGANIZATION_SYSTEM
                        + "|" + mapper.hospital().identifier());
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
