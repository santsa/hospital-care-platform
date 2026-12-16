package com.hospitalcare.emergency.arrival.adapter.out.fhir;

/**
 * The hospital this service runs for, recorded as the FHIR {@code Organization} that provides each encounter.
 *
 * @param identifier hospital code, unique within {@link FhirArrivalMapper#ORGANIZATION_SYSTEM}
 * @param name display name of the hospital
 */
record HospitalOrganization(String identifier, String name) {}
