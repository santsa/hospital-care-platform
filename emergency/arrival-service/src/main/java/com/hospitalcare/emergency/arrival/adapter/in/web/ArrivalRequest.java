package com.hospitalcare.emergency.arrival.adapter.in.web;

import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalCommand;
import java.time.LocalDate;

/** JSON body of {@code POST /arrivals}. */
record ArrivalRequest(
        String medicalRecordNumber, String givenName, String familyName, LocalDate birthDate, String chiefComplaint) {

    RegisterArrivalCommand toCommand() {
        return new RegisterArrivalCommand(medicalRecordNumber, givenName, familyName, birthDate, chiefComplaint);
    }
}
