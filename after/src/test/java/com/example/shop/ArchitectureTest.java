package com.example.shop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** 패키지 의존 방향을 테스트로 고정한다. 규칙을 어기면 이 테스트가 깨진다. */
class ArchitectureTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.example.shop");
    }

    @Test
    void 도메인은_스프링_JDBC_JSON에_의존하지_않는다() {
        noClasses().that().resideInAPackage("..order.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "java.sql..", "javax.sql..", "tools.jackson..", "com.fasterxml.jackson..", "org.slf4j..")
                .check(classes);
    }

    @Test
    void 도메인은_애플리케이션과_어댑터를_모른다() {
        noClasses().that().resideInAPackage("..order.domain..")
                .should().dependOnClassesThat().resideInAnyPackage("..order.application..", "..order.adapter..")
                .check(classes);
    }

    @Test
    void 애플리케이션은_어댑터와_JDBC를_모른다() {
        noClasses().that().resideInAPackage("..order.application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..order.adapter..", "org.springframework.jdbc..", "java.sql..", "javax.sql..")
                .check(classes);
    }

    @Test
    void 웹_어댑터와_저장_어댑터는_서로를_모른다() {
        noClasses().that().resideInAPackage("..adapter.in.web..")
                .should().dependOnClassesThat().resideInAPackage("..adapter.out..")
                .check(classes);
        noClasses().that().resideInAPackage("..adapter.out..")
                .should().dependOnClassesThat().resideInAPackage("..adapter.in..")
                .check(classes);
    }

    @Test
    void JDBC는_저장_어댑터에서만_쓴다() {
        noClasses().that().resideOutsideOfPackage("..adapter.out.persistence..")
                .should().dependOnClassesThat().resideInAnyPackage("org.springframework.jdbc..", "java.sql..", "javax.sql..")
                .check(classes);
    }
}
