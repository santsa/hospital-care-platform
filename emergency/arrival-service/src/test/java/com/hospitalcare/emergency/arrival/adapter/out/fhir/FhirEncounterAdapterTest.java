package com.hospitalcare.emergency.arrival.adapter.out.fhir;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;
import com.hospitalcare.emergency.arrival.domain.Patient;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.HTTPVerb;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Resource;
import org.junit.jupiter.api.Test;

class FhirEncounterAdapterTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC);

    private final RecordingTransactionClient fhirClient = new RecordingTransactionClient();
    private final FhirEncounterAdapter adapter = new FhirEncounterAdapter(
            fhirClient, new FhirArrivalMapper(new HospitalOrganization("HOSP-001", "Synthetic General Hospital")));

    @Test
    void saves_hospital_patient_and_encounter_in_a_single_fhir_transaction() {
        adapter.save(openEncounter());

        assertThat(fhirClient.sentBundles).singleElement()
                .satisfies(bundle -> {
                    assertThat(bundle.getType()).isEqualTo(Bundle.BundleType.TRANSACTION);
                    assertThat(bundle.getEntry()).hasSize(3);
                });
    }

    @Test
    void creates_the_patient_only_if_no_patient_has_the_same_medical_record_number() {
        adapter.save(openEncounter());

        BundleEntryComponent patientEntry = sentEntry(org.hl7.fhir.r4.model.Patient.class);
        assertThat(patientEntry.getRequest().getMethod()).isEqualTo(HTTPVerb.POST);
        assertThat(patientEntry.getRequest().getUrl()).isEqualTo("Patient");
        assertThat(patientEntry.getRequest().getIfNoneExist())
                .isEqualTo("identifier=" + FhirArrivalMapper.MEDICAL_RECORD_NUMBER_SYSTEM + "|MRN-000123");
    }

    @Test
    void creates_the_encounter_referencing_the_patient_of_the_same_transaction() {
        adapter.save(openEncounter());

        BundleEntryComponent patientEntry = sentEntry(org.hl7.fhir.r4.model.Patient.class);
        BundleEntryComponent encounterEntry = sentEntry(Encounter.class);
        assertThat(patientEntry.getFullUrl()).startsWith("urn:uuid:");
        assertThat(encounterEntry.getRequest().getMethod()).isEqualTo(HTTPVerb.POST);
        assertThat(encounterEntry.getRequest().getUrl()).isEqualTo("Encounter");
        assertThat(((Encounter) encounterEntry.getResource()).getSubject().getReference())
                .isEqualTo(patientEntry.getFullUrl());
    }

    @Test
    void creates_the_hospital_only_if_no_organization_has_the_same_code() {
        adapter.save(openEncounter());

        BundleEntryComponent organizationEntry = sentEntry(Organization.class);
        assertThat(organizationEntry.getRequest().getMethod()).isEqualTo(HTTPVerb.POST);
        assertThat(organizationEntry.getRequest().getUrl()).isEqualTo("Organization");
        assertThat(organizationEntry.getRequest().getIfNoneExist())
                .isEqualTo("identifier=" + FhirArrivalMapper.ORGANIZATION_SYSTEM + "|HOSP-001");
    }

    @Test
    void creates_the_encounter_with_the_hospital_of_the_same_transaction_as_service_provider() {
        adapter.save(openEncounter());

        BundleEntryComponent organizationEntry = sentEntry(Organization.class);
        BundleEntryComponent encounterEntry = sentEntry(Encounter.class);
        assertThat(organizationEntry.getFullUrl()).startsWith("urn:uuid:");
        assertThat(((Encounter) encounterEntry.getResource()).getServiceProvider().getReference())
                .isEqualTo(organizationEntry.getFullUrl());
    }

    private BundleEntryComponent sentEntry(Class<? extends Resource> resourceType) {
        List<BundleEntryComponent> entries = fhirClient.sentBundles.getFirst().getEntry();
        return entries.stream()
                .filter(entry -> resourceType.isInstance(entry.getResource()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No " + resourceType.getSimpleName() + " entry was sent"));
    }

    private static EmergencyEncounter openEncounter() {
        Patient patient = Patient.register("MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), CLOCK);
        return EmergencyEncounter.open(patient, "Chest pain", CLOCK);
    }

    /** Records the bundles the adapter sends instead of calling a FHIR server. */
    private static final class RecordingTransactionClient implements FhirTransactionClient {

        private final List<Bundle> sentBundles = new ArrayList<>();

        @Override
        public Bundle transaction(Bundle bundle) {
            sentBundles.add(bundle);
            return new Bundle().setType(Bundle.BundleType.TRANSACTIONRESPONSE);
        }
    }
}
