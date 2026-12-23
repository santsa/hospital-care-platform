package com.hospitalcare.emergency.arrival;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackages;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

/**
 * Architecture rules for this service, enforced as tests (see ADR-0002 and ADR-0005).
 *
 * <p>Any violation of the hexagonal architecture makes {@code ./mvnw verify} fail.
 * Rules allow empty packages so they apply as soon as real code is added.
 */
@AnalyzeClasses(packages = "com.hospitalcare.emergency.arrival",
        importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    private static final String BASE = "com.hospitalcare.emergency.arrival";

    /**
     * Dependencies always point inwards: adapter → application → domain.
     * The {@code config} package assembles the layers and may depend on all of them (ADR-0009).
     */
    @ArchTest
    static final ArchRule dependencies_point_inwards = onionArchitecture()
            .domainModels(BASE + ".domain..")
            .applicationServices(BASE + ".application..")
            .adapter("inbound", BASE + ".adapter.in..")
            .adapter("outbound", BASE + ".adapter.out..")
            .withOptionalLayers(true)
            .ignoreDependency(resideInAPackage(BASE + ".config.."), DescribedPredicate.alwaysTrue())
            .allowEmptyShould(true);

    /** The domain is plain Java: no Spring, FHIR, Kafka, Jackson or Jakarta. */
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

    /** Inbound adapters never call outbound adapters directly; they go through a port. */
    @ArchTest
    static final ArchRule inbound_adapters_do_not_use_outbound_adapters = noClasses()
            .that().resideInAPackage(BASE + ".adapter.in..")
            .should().dependOnClassesThat().resideInAPackage(BASE + ".adapter.out..")
            .allowEmptyShould(true);

    /** The application layer is plain Java as well; Spring wiring lives in the {@code config} package (ADR-0009). */
    @ArchTest
    static final ArchRule application_is_framework_free = noClasses()
            .that().resideInAPackage(BASE + ".application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..",
                    "org.hl7.fhir..",
                    "ca.uhn.fhir..",
                    "org.apache.kafka..",
                    "com.fasterxml.jackson..",
                    "tools.jackson..",
                    "jakarta..")
            .allowEmptyShould(true);

    /** Services are isolated: only {@code shared-kernel} may be imported from the rest of the platform. */
    @ArchTest
    static final ArchRule service_does_not_import_other_services_or_modules = noClasses()
            .that().resideInAPackage(BASE + "..")
            .should().dependOnClassesThat(resideInAPackage("com.hospitalcare..")
                    .and(resideOutsideOfPackages(BASE + "..", "com.hospitalcare.sharedkernel..")));
}
