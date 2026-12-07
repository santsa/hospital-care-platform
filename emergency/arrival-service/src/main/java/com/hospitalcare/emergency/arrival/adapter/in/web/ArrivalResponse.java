package com.hospitalcare.emergency.arrival.adapter.in.web;

import java.util.UUID;

/** JSON body returned when an arrival is registered. */
record ArrivalResponse(UUID encounterId) {
}
