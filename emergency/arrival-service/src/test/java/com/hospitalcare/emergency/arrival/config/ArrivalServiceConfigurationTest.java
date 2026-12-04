package com.hospitalcare.emergency.arrival.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospitalcare.emergency.arrival.adapter.out.memory.InMemoryEncounterAdapter;
import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalCommand;
import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalUseCase;
import com.hospitalcare.emergency.arrival.domain.EncounterId;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ArrivalServiceConfigurationTest {

    @Autowired
    private RegisterArrivalUseCase registerArrival;

    @Autowired
    private InMemoryEncounterAdapter encounters;

    @Test
    void registers_an_arrival_through_the_application_context() {
        RegisterArrivalCommand command = new RegisterArrivalCommand(
                "MRN-000123", "Jane", "Doe", LocalDate.of(1980, 5, 17), "Chest pain");

        EncounterId id = registerArrival.registerArrival(command);

        assertThat(encounters.findById(id)).isPresent();
    }
}
