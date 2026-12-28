package com.hospitalcare.emergency.triage.adapter.in.kafka;

import com.hospitalcare.emergency.triage.application.port.in.OpenTriageCaseUseCase;
import org.springframework.kafka.annotation.KafkaListener;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/** Opens a triage case for each {@code PatientArrived} event received on the {@value #TOPIC} topic. */
public class PatientArrivedListener {

    static final String TOPIC = "emergency.patient-arrived";
    static final String GROUP_ID = "emergency-triage-service";

    private final OpenTriageCaseUseCase openTriageCase;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public PatientArrivedListener(OpenTriageCaseUseCase openTriageCase) {
        this.openTriageCase = openTriageCase;
    }

    @KafkaListener(topics = TOPIC, groupId = GROUP_ID)
    public void onPatientArrived(String payload) {
        openTriageCase.openTriageCase(read(payload).toCommand());
    }

    private PatientArrivedMessage read(String payload) {
        try {
            return jsonMapper.readValue(payload, PatientArrivedMessage.class);
        } catch (JacksonException e) {
            // The cause is left out on purpose: its message can quote patient data from the payload.
            throw new IllegalArgumentException("PatientArrived message cannot be read");
        }
    }
}
