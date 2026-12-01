package com.hospitalcare.emergency.arrival;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de arranque del servicio de llegada a urgencias.
 *
 * <p>Esta clase es "infraestructura": solo arranca Spring. Vive en el paquete raíz
 * para que Spring escanee {@code domain}, {@code application} y {@code adapter}.
 */
@SpringBootApplication
public class ArrivalServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArrivalServiceApplication.class, args);
    }
}
