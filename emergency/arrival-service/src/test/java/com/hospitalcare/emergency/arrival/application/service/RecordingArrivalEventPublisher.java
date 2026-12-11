package com.hospitalcare.emergency.arrival.application.service;

import com.hospitalcare.emergency.arrival.application.port.out.ArrivalEventPublisher;
import com.hospitalcare.emergency.arrival.domain.PatientArrived;
import java.util.ArrayList;
import java.util.List;

/** Records published events for application service tests. */
class RecordingArrivalEventPublisher implements ArrivalEventPublisher {

    private final List<PatientArrived> published = new ArrayList<>();

    @Override
    public void publish(PatientArrived event) {
        published.add(event);
    }

    List<PatientArrived> published() {
        return List.copyOf(published);
    }
}
