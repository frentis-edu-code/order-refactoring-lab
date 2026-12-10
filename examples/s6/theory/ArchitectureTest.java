package theory;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

/** 6교시 이론(ArchUnit)의 예시 테스트. 컴파일만 확인한다. com.example.library는 교재 그림 속 도서관 서비스의 패키지다. */
class ArchitectureTest {

    @Test
    void 업무_규칙은_JDBC를_모른다() {
        JavaClasses classes = new ClassFileImporter()
                .importPackages("com.example.library");
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("org.springframework.jdbc..")
                .check(classes);
    }
}
