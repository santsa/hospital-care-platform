package com.hospitalcare.emergency.arrival.adapter.out.fhir;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.arrival.domain.EmergencyEncounter;
import com.hospitalcare.emergency.arrival.domain.Patient;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.Organization;
import org.junit.jupiter.api.Test;

class FhirArrivalMapperTest {

    private static final Instant NOW = Instant.parse("2026-12-04T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final Patient PATIENT =
            Patient.register("MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), CLOCK);

    private static final HospitalOrganization HOSPITAL =
            new HospitalOrganization("HOSP-001", "Synthetic General Hospital");

    private final FhirArrivalMapper mapper = new FhirArrivalMapper(HOSPITAL);

    @Test
    void maps_the_configured_hospital_to_an_active_fhir_organization_identified_by_its_code() {
        Organization organization = mapper.toFhirOrganization();

        Identifier identifier = organization.getIdentifierFirstRep();
        assertThat(identifier.getSystem()).isEqualTo(FhirArrivalMapper.ORGANIZATION_SYSTEM);
        assertThat(identifier.getValue()).isEqualTo("HOSP-001");
        assertThat(organization.getName()).isEqualTo("Synthetic General Hospital");
        assertThat(organization.getActive()).isTrue();
    }

    @Test
    void maps_patient_to_fhir_patient_identified_by_medical_record_number() {
        org.hl7.fhir.r4.model.Patient fhirPatient = mapper.toFhirPatient(PATIENT);

        Identifier identifier = fhirPatient.getIdentifierFirstRep();
        assertThat(identifier.getSystem()).isEqualTo(FhirArrivalMapper.MEDICAL_RECORD_NUMBER_SYSTEM);
        assertThat(identifier.getValue()).isEqualTo("MRN-000123");
        assertThat(fhirPatient.getNameFirstRep().getFamily()).isEqualTo("Doe");
        assertThat(fhirPatient.getNameFirstRep().getGivenAsSingleString()).isEqualTo("Jane");
        assertThat(fhirPatient.getBirthDateElement().getValueAsString()).isEqualTo("1980-05-17");
    }

    @Test
    void maps_encounter_to_arrived_emergency_fhir_encounter_for_the_given_patient_and_hospital() {
        EmergencyEncounter encounter = EmergencyEncounter.open(PATIENT, "Chest pain", CLOCK);

        Encounter fhirEncounter = mapper.toFhirEncounter(encounter, "Patient/42", "Organization/7");

        assertThat(fhirEncounter.getIdentifierFirstRep().getSystem())
                .isEqualTo(FhirArrivalMapper.ENCOUNTER_ID_SYSTEM);
        assertThat(fhirEncounter.getIdentifierFirstRep().getValue())
                .isEqualTo(encounter.id().value().toString());
        assertThat(fhirEncounter.getStatus()).isEqualTo(Encounter.EncounterStatus.ARRIVED);
        assertThat(fhirEncounter.getClass_().getSystem())
                .isEqualTo("http://terminology.hl7.org/CodeSystem/v3-ActCode");
        assertThat(fhirEncounter.getClass_().getCode()).isEqualTo("EMER");
        assertThat(fhirEncounter.getSubject().getReference()).isEqualTo("Patient/42");
        assertThat(fhirEncounter.getServiceProvider().getReference()).isEqualTo("Organization/7");
        assertThat(fhirEncounter.getPeriod().getStart()).isEqualTo(Date.from(NOW));
        assertThat(fhirEncounter.getReasonCodeFirstRep().getText()).isEqualTo("Chest pain");
    }
}
