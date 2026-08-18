package br.vcsaude.oncoia.core;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "br.vcsaude.oncoia.core", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule patientDoesNotDependOnAssessment = noClasses()
            .that().resideInAPackage("..patient..")
            .should().dependOnClassesThat().resideInAPackage("..assessment..");

    @ArchTest
    static final ArchRule identityDoesNotDependOnAssessment = noClasses()
            .that().resideInAPackage("..identity..")
            .should().dependOnClassesThat().resideInAPackage("..assessment..");

    @ArchTest
    static final ArchRule knowledgeDoesNotDependOnAssessment = noClasses()
            .that().resideInAPackage("..knowledge..")
            .should().dependOnClassesThat().resideInAPackage("..assessment..");

    @ArchTest
    static final ArchRule ragDoesNotDependOnAssessment = noClasses()
            .that().resideInAPackage("..rag..")
            .should().dependOnClassesThat().resideInAPackage("..assessment..");

    @ArchTest
    static final ArchRule modelgovDoesNotDependOnAssessment = noClasses()
            .that().resideInAPackage("..modelgov..")
            .should().dependOnClassesThat().resideInAPackage("..assessment..");

    @ArchTest
    static final ArchRule researchDoesNotDependOnQueue = noClasses()
            .that().resideInAPackage("..research..")
            .should().dependOnClassesThat().resideInAPackage("..queue..");

    @ArchTest
    static final ArchRule patientDoesNotDependOnResearch = noClasses()
            .that().resideInAPackage("..patient..")
            .should().dependOnClassesThat().resideInAPackage("..research..");

    @ArchTest
    static final ArchRule reportingDoesNotUseForeignRepositories = noClasses()
            .that().resideInAPackage("..reporting..")
            .should().dependOnClassesThat().haveSimpleNameEndingWith("Repository");

    @ArchTest
    static final ArchRule controllersDoNotUseRepositories = noClasses()
            .that().haveSimpleNameEndingWith("Controller")
            .should().dependOnClassesThat().haveSimpleNameEndingWith("Repository");

    @ArchTest
    static final ArchRule controllersDoNotUseEntities = noClasses()
            .that().haveSimpleNameEndingWith("Controller")
            .should().dependOnClassesThat().haveSimpleNameEndingWith("Entity");

    @ArchTest
    static final ArchRule assessmentDoesNotUseForeignRepositories = noClasses()
            .that().resideInAPackage("..assessment..")
            .should().dependOnClassesThat(foreignRepository("..assessment.."));

    @ArchTest
    static final ArchRule patientDoesNotUseForeignRepositories = noClasses()
            .that().resideInAPackage("..patient..")
            .should().dependOnClassesThat(foreignRepository("..patient.."));

    @ArchTest
    static final ArchRule interopDoesNotUseForeignRepositories = noClasses()
            .that().resideInAPackage("..interop..")
            .should().dependOnClassesThat(foreignRepository("..interop.."));

    private static DescribedPredicate<JavaClass> foreignRepository(String ownerPackage) {
        return simpleNameEndingWith("Repository")
                .and(resideInAPackage("br.vcsaude.oncoia.."))
                .and(resideOutsideOfPackage(ownerPackage));
    }
}
