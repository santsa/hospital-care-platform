package com.hospitalcare.emergency.arrival.domain;

/** Argument checks shared by the domain factories. Violations throw {@link IllegalArgumentException}. */
final class DomainPreconditions {

    private DomainPreconditions() {
    }

    static void requirePresent(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }

    static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }
}
