package com.hospitalcare.emergency.arrival.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalCommand;
import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalUseCase;
import com.hospitalcare.emergency.arrival.domain.EncounterId;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(ArrivalController.class)
class ArrivalControllerTest {

    private static final EncounterId ENCOUNTER_ID =
            new EncounterId(UUID.fromString("3f2b1c9e-8d7a-4e6f-9b5c-1a2d3e4f5a6b"));

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private RegisterArrivalUseCase registerArrival;

    @Test
    void registers_arrival_and_returns_created_encounter() {
        RegisterArrivalCommand command = new RegisterArrivalCommand(
                "MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), "Chest pain");
        given(registerArrival.registerArrival(command)).willReturn(ENCOUNTER_ID);

        var response = mvc.post().uri("/arrivals")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "medicalRecordNumber": "MRN-000123",
                          "givenName": "Jane",
                          "familyName": "Doe",
                          "birthDate": "1980-05-17",
                          "chiefComplaint": "Chest pain"
                        }
                        """);

        assertThat(response)
                .hasStatus(HttpStatus.CREATED)
                .hasHeader("Location", "http://localhost/arrivals/" + ENCOUNTER_ID.value())
                .bodyJson().extractingPath("$.encounterId").isEqualTo(ENCOUNTER_ID.value().toString());
        verify(registerArrival).registerArrival(command);
    }

    @Test
    void rejects_arrival_that_violates_a_domain_rule_with_bad_request() {
        given(registerArrival.registerArrival(any()))
                .willThrow(new IllegalArgumentException("Chief complaint is required"));

        var response = mvc.post().uri("/arrivals")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "medicalRecordNumber": "MRN-000123",
                          "givenName": "Jane",
                          "familyName": "Doe",
                          "birthDate": "1980-05-17",
                          "chiefComplaint": " "
                        }
                        """);

        assertThat(response)
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response).bodyJson().extractingPath("$.title").isEqualTo("Invalid arrival data");
        assertThat(response).bodyJson().extractingPath("$.detail").isEqualTo("Chief complaint is required");
    }

    @Test
    void rejects_malformed_request_body_with_bad_request() {
        var response = mvc.post().uri("/arrivals")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "birthDate": "not-a-date" }
                        """);

        assertThat(response)
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        verifyNoInteractions(registerArrival);
    }
}
