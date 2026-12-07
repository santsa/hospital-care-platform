package com.hospitalcare.emergency.arrival.adapter.out.fhir;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import ca.uhn.fhir.rest.client.api.ServerValidationModeEnum;
import org.hl7.fhir.r4.model.Bundle;

/** {@link FhirTransactionClient} backed by the HAPI FHIR generic REST client. */
class HapiFhirTransactionClient implements FhirTransactionClient {

    private final IGenericClient client;

    HapiFhirTransactionClient(String baseUrl) {
        FhirContext context = FhirContext.forR4();
        context.getRestfulClientFactory().setServerValidationMode(ServerValidationModeEnum.NEVER);
        this.client = context.newRestfulGenericClient(baseUrl);
    }

    @Override
    public Bundle transaction(Bundle bundle) {
        return client.transaction().withBundle(bundle).execute();
    }
}
