package com.example.trading.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class HexagonalArchitectureTest {

    private static final String CORE_PACKAGE = "com.example.trading.core..";
    private static final String USECASES_PACKAGE = "com.example.trading.usecases..";
    private static final String ADAPTERS_PACKAGE = "com.example.trading.adapters..";
    private static final String API_PORTS_PACKAGE = "com.example.trading.usecases.api..";
    private static final String SPI_PORTS_PACKAGE = "com.example.trading.usecases.spi..";
    private static final String WEB_PACKAGE = "com.example.trading.adapters.web..";
    private static final String PERSISTENCE_PACKAGE = "com.example.trading.adapters.persistence..";
    private static final String CACHE_PACKAGE = "com.example.trading.adapters.cache..";
    private static final String SPRING_PACKAGE = "org.springframework..";
    private static final String AWS_PACKAGE = "software.amazon.awssdk..";
    private static final String JAKARTA_PACKAGE = "jakarta..";
    private static final String LOMBOK_PACKAGE = "lombok..";

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setUp() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.example.trading");
    }

    @Nested
    @DisplayName("Domain (core) isolation rules")
    class DomainIsolation {

        @Test
        void domain_should_not_depend_on_spring() {
            noClasses()
                    .that().resideInAPackage(CORE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(SPRING_PACKAGE)
                    .because("Core module must be framework-free")
                    .check(importedClasses);
        }

        @Test
        void domain_should_not_depend_on_adapters() {
            noClasses()
                    .that().resideInAPackage(CORE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(ADAPTERS_PACKAGE)
                    .because("Core module must not depend on adapters — dependency direction is outer to inner")
                    .check(importedClasses);
        }

        @Test
        void domain_should_not_depend_on_usecases() {
            noClasses()
                    .that().resideInAPackage(CORE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(USECASES_PACKAGE)
                    .because("Core module must not depend on usecases — it is the innermost layer")
                    .check(importedClasses);
        }

        @Test
        void domain_should_not_depend_on_aws_sdk() {
            noClasses()
                    .that().resideInAPackage(CORE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(AWS_PACKAGE)
                    .because("Core module must not depend on AWS SDK — infrastructure concern")
                    .check(importedClasses);
        }

        @Test
        void domain_should_not_depend_on_jakarta() {
            noClasses()
                    .that().resideInAPackage(CORE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(JAKARTA_PACKAGE)
                    .because("Core module must not depend on Jakarta — framework concern")
                    .check(importedClasses);
        }

        @Test
        void domain_should_not_use_lombok() {
            noClasses()
                    .that().resideInAPackage(CORE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(LOMBOK_PACKAGE)
                    .because("Core module should use Java records and plain Java — no Lombok")
                    .check(importedClasses);
        }
    }

    @Nested
    @DisplayName("Application (usecases) isolation rules")
    class ApplicationIsolation {

        @Test
        void application_should_not_depend_on_adapters() {
            noClasses()
                    .that().resideInAPackage(USECASES_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(ADAPTERS_PACKAGE)
                    .because("Usecases module must not depend on adapters")
                    .check(importedClasses);
        }

        @Test
        void application_should_not_depend_on_spring() {
            noClasses()
                    .that().resideInAPackage(USECASES_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(SPRING_PACKAGE)
                    .because("Usecases module must be framework-free")
                    .check(importedClasses);
        }

        @Test
        void application_should_not_depend_on_aws_sdk() {
            noClasses()
                    .that().resideInAPackage(USECASES_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(AWS_PACKAGE)
                    .because("Usecases module must not depend on AWS SDK — infrastructure concern")
                    .check(importedClasses);
        }

        @Test
        void application_should_not_depend_on_jakarta() {
            noClasses()
                    .that().resideInAPackage(USECASES_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(JAKARTA_PACKAGE)
                    .because("Usecases module must not depend on Jakarta — framework concern")
                    .check(importedClasses);
        }
    }

    @Nested
    @DisplayName("Ports must be interfaces")
    class PortRules {

        @Test
        void ports_should_be_interfaces_api() {
            classes()
                    .that().resideInAPackage(API_PORTS_PACKAGE)
                    .should().beInterfaces()
                    .because("Inbound (API) ports must be interfaces — implemented by use case services")
                    .check(importedClasses);
        }

        @Test
        void ports_should_be_interfaces_spi() {
            classes()
                    .that().resideInAPackage(SPI_PORTS_PACKAGE)
                    .should().beInterfaces()
                    .because("Outbound (SPI) ports must be interfaces — implemented by adapters")
                    .check(importedClasses);
        }
    }

    @Nested
    @DisplayName("Adapter independence rules")
    class AdapterIndependence {

        @Test
        void adapters_web_should_not_depend_on_persistence() {
            noClasses()
                    .that().resideInAPackage(WEB_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(PERSISTENCE_PACKAGE)
                    .because("Web adapters must not depend on persistence adapters — adapters are independent")
                    .check(importedClasses);
        }

        @Test
        void adapters_persistence_should_not_depend_on_web() {
            noClasses()
                    .that().resideInAPackage(PERSISTENCE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(WEB_PACKAGE)
                    .because("Persistence adapters must not depend on web adapters — adapters are independent")
                    .check(importedClasses);
        }

        @Test
        void adapters_cache_should_not_depend_on_web() {
            noClasses()
                    .that().resideInAPackage(CACHE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(WEB_PACKAGE)
                    .because("Cache adapters must not depend on web adapters — adapters are independent")
                    .check(importedClasses);
        }

        @Test
        void adapters_cache_should_not_depend_on_persistence() {
            noClasses()
                    .that().resideInAPackage(CACHE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(PERSISTENCE_PACKAGE)
                    .because("Cache adapters must not depend on persistence adapters — adapters are independent")
                    .check(importedClasses);
        }

        @Test
        void adapters_web_should_not_depend_on_cache() {
            noClasses()
                    .that().resideInAPackage(WEB_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(CACHE_PACKAGE)
                    .because("Web adapters must not depend on cache adapters — adapters are independent")
                    .check(importedClasses);
        }

        @Test
        void adapters_persistence_should_not_depend_on_cache() {
            noClasses()
                    .that().resideInAPackage(PERSISTENCE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage(CACHE_PACKAGE)
                    .because("Persistence adapters must not depend on cache adapters — adapters are independent")
                    .check(importedClasses);
        }
    }

    @Nested
    @DisplayName("Dependency direction rules")
    class DependencyDirection {

        @Test
        void adapters_should_access_domain_only_through_ports() {
            noClasses()
                    .that().resideInAPackage(WEB_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage("com.example.trading.usecases.service..")
                    .because("Web adapters should depend on ports, not directly on use case implementations")
                    .check(importedClasses);
        }

        @Test
        void persistence_should_access_domain_only_through_ports() {
            noClasses()
                    .that().resideInAPackage(PERSISTENCE_PACKAGE)
                    .should().dependOnClassesThat().resideInAPackage("com.example.trading.usecases.service..")
                    .because("Persistence adapters should depend on ports, not directly on use case implementations")
                    .check(importedClasses);
        }
    }
}
