package com.hospitalcare.emergency.triage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the emergency triage service.
 *
 * <p>Lives in the root package so component scanning covers
 * {@code domain}, {@code application} and {@code adapter}.
 */
@SpringBootApplication
public class TriageServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TriageServiceApplication.class, args);
    }
}
