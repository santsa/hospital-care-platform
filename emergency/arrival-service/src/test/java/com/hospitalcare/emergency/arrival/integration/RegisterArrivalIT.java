package com.hospitalcare.emergency.arrival.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Patient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

/**
 * Registers arrivals through the REST API against real HAPI FHIR and Kafka containers, with the images of
 * {@code infrastructure/local/compose.yaml}. Access tokens are simulated: token validation is covered by the security
 * configuration tests.
 *
 * <p>Container addresses are registered as properties before the context starts, because the FHIR and Kafka
 * adapters are activated by {@code hospitalcare.fhir.base-url} and {@code spring.kafka.bootstrap-servers}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class RegisterArrivalIT {

    @Container
    private static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:4.4.0");

    @Container
    private static final GenericContainer<?> FHIR = new GenericContainer<>("hapiproject/hapi:v8.12.0-2")
            .withExposedPorts(8080)
            .withEnv("hapi.fhir.fhir_version", "R4")
            .waitingFor(Wait.forHttp("/fhir/metadata").forStatusCode(200).withStartupTimeout(Duration.ofMinutes(3)));

    @DynamicPropertySource
    static void infrastructureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("hospitalcare.fhir.base-url",
                () -> "http://" + FHIR.getHost() + ":" + FHIR.getMappedPort(8080) + "/fhir");
    }

    private static final String MRN_SYSTEM = "https://hospitalcare.example/fhir/sid/mrn";
    private static final String ENCOUNTER_SYSTEM = "https://hospitalcare.example/fhir/sid/encounter-id";
    private static final String ORGANIZATION_SYSTEM = "https://hospitalcare.example/fhir/sid/organization";

    @Autowired
    private MockMvcTester mvc;

    @Value("${hospitalcare.fhir.base-url}")
    private String fhirBaseUrl;

    @Test
    void stores_the_patient_and_an_emergency_encounter_provided_by_the_hospital() {
        String encounterId = registerArrival("MRN-IT-0001");

        Encounter encounter = singleResult(fhir().search().forResource(Encounter.class)
                .where(Encounter.IDENTIFIER.exactly().systemAndCode(ENCOUNTER_SYSTEM, encounterId))
                .returnBundle(Bundle.class).execute(), Encounter.class);
        Patient patient = singleResult(fhir().search().forResource(Patient.class)
                .where(Patient.IDENTIFIER.exactly().systemAndCode(MRN_SYSTEM, "MRN-IT-0001"))
                .returnBundle(Bundle.class).execute(), Patient.class);
        Organization hospital = singleResult(fhir().search().forResource(Organization.class)
                .where(Organization.IDENTIFIER.exactly().systemAndCode(ORGANIZATION_SYSTEM, "HOSP-001"))
                .returnBundle(Bundle.class).execute(), Organization.class);

        assertThat(encounter.getStatus()).isEqualTo(Encounter.EncounterStatus.ARRIVED);
        assertThat(encounter.getClass_().getCode()).isEqualTo("EMER");
        assertThat(encounter.getSubject().getReferenceElement().getIdPart())
                .isEqualTo(patient.getIdElement().getIdPart());
        assertThat(encounter.getServiceProvider().getReferenceElement().getIdPart())
                .isEqualTo(hospital.getIdElement().getIdPart());
    }

    @Test
    void reuses_the_patient_of_a_returning_medical_record_number() {
        registerArrival("MRN-IT-0002");
        registerArrival("MRN-IT-0002");

        Bundle patients = fhir().search().forResource(Patient.class)
                .where(Patient.IDENTIFIER.exactly().systemAndCode(MRN_SYSTEM, "MRN-IT-0002"))
                .returnBundle(Bundle.class).execute();

        assertThat(patients.getEntry()).hasSize(1);
    }

    @Test
    void publishes_patient_arrived_keyed_by_encounter() {
        String encounterId = registerArrival("MRN-IT-0003");

        ConsumerRecord<String, String> event = consumePatientArrived(encounterId);

        assertThat(event.value())
                .contains("\"eventType\":\"PatientArrived\"")
                .contains("\"encounterId\":\"" + encounterId + "\"")
                .contains("\"medicalRecordNumber\":\"MRN-IT-0003\"");
    }

    private String registerArrival(String medicalRecordNumber) {
        var response = mvc.post().uri("/arrivals")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMISSION_CLERK")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "medicalRecordNumber": "%s",
                          "givenName": "Jane",
                          "familyName": "Doe",
                          "birthDate": "1980-05-17",
                          "chiefComplaint": "Chest pain"
                        }
                        """.formatted(medicalRecordNumber))
                .exchange();

        assertThat(response).hasStatus(HttpStatus.CREATED);
        return response.getResponse().getHeader("Location").replaceAll(".*/", "");
    }

    private IGenericClient fhir() {
        return FhirContext.forR4Cached().newRestfulGenericClient(fhirBaseUrl);
    }

    private static <T> T singleResult(Bundle bundle, Class<T> type) {
        assertThat(bundle.getEntry()).hasSize(1);
        return type.cast(bundle.getEntryFirstRep().getResource());
    }

    private ConsumerRecord<String, String> consumePatientArrived(String encounterId) {
        Map<String, Object> config = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "register-arrival-it-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (var consumer = new KafkaConsumer<>(config, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of("emergency.patient-arrived"));
            long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
            while (System.nanoTime() < deadline) {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(500))) {
                    if (encounterId.equals(record.key())) {
                        return record;
                    }
                }
            }
        }
        throw new AssertionError("No PatientArrived event for encounter " + encounterId);
    }
}
