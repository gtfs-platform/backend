package korzeniowski.mateusz.dev.app

import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import org.springframework.modulith.core.ApplicationModules
import spock.lang.Shared
import spock.lang.Specification
import spock.lang.Subject

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses

class ArchitectureSpec extends Specification {
    @Subject
    @Shared
    ApplicationModules underTest = ApplicationModules.of(MpkLodzApiApplication)

    @Shared
    JavaClasses productionClasses = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("korzeniowski.mateusz.dev.app")

    def "should keep application modules acyclic and access only their exposed packages"() {
        when:
        underTest.verify()

        then:
        noExceptionThrown()
    }

    def "should keep domain packages free of framework dependencies"() {
        given:
        // package-info only carries the Spring Modulith named interface annotation
        def rule = noClasses().that().resideInAPackage("korzeniowski.mateusz.dev.app.*.domain..")
            .and().doNotHaveSimpleName("package-info")
            .should().dependOnClassesThat().resideInAnyPackage(
                "org.springframework..",
                "org.jooq..",
                "com.fasterxml.jackson..",
                "tools.jackson..",
                "io.swagger..",
                "lombok.."
            )

        when:
        rule.check(productionClasses)

        then:
        noExceptionThrown()
    }

}
