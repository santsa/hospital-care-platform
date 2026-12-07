package com.hospitalcare.emergency.arrival.adapter.out.fhir;

import org.hl7.fhir.r4.model.Bundle;

/** Sends FHIR transaction bundles to a FHIR server. */
interface FhirTransactionClient {

    Bundle transaction(Bundle bundle);
}
