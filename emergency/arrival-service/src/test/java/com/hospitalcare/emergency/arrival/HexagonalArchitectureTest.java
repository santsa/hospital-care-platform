package com.hospitalcare.emergency.arrival;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

/**
 * Reglas de arquitectura del servicio, ejecutadas como tests (ver ADR-0002 y ADR-0005).
 *
 * <p>Si alguien rompe la arquitectura hexagonal, {@code ./mvnw verify} falla.
 * Las reglas se escriben ahora, con los paquetes aún vacíos, para que vigilen
 * desde el primer commit con código real.
 */
@AnalyzeClasses(packages = "com.hospitalcare.emergency.arrival",
        importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    private static final String BASE = "com.hospitalcare.emergency.arrival";

    /** Las dependencias apuntan siempre hacia el dominio: adapter → application → domain. */
    @ArchTest
    static final ArchRule dependencies_point_inwards = onionArchitecture()
            .domainModels(BASE + ".domain..")
            .applicationServices(BASE + ".application..")
            .adapter("inbound", BASE + ".adapter.in..")
            .adapter("outbound", BASE + ".adapter.out..")
            .withOptionalLayers(true)
            .allowEmptyShould(true);

    /** El dominio es Java puro: ni Spring, ni FHIR, ni Kafka, ni Jackson, ni Jakarta. */
    @ArchTest
    static final ArchRule domain_is_framework_free = noClasses()
            .that().resideInAPackage(BASE + ".domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..",
                    "org.hl7.fhir..",
                    "ca.uhn.fhir..",
                    "org.apache.kafka..",
                    "com.fasterxml.jackson..",
                    "tools.jackson..",
                    "jakarta..")
            .allowEmptyShould(true);

    /** Los adaptadores de entrada no hablan directamente con los de salida: pasan por un puerto. */
    @ArchTest
    static final ArchRule inbound_adapters_do_not_use_outbound_adapters = noClasses()
            .that().resideInAPackage(BASE + ".adapter.in..")
            .should().dependOnClassesThat().resideInAPackage(BASE + ".adapter.out..")
            .allowEmptyShould(true);
}
