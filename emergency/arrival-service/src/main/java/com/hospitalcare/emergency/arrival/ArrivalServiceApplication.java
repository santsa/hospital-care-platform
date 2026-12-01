package com.hospitalcare.emergency.arrival;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the emergency arrival service.
 *
 * <p>Lives in the root package so component scanning covers
 * {@code domain}, {@code application} and {@code adapter}.
 */
@SpringBootApplication
public class ArrivalServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArrivalServiceApplication.class, args);
    }
}
