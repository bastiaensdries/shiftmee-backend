package fact.it.registrationservice;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
import org.springframework.beans.factory.annotation.Autowired;

/** De architectuurregels uit docs/testen.md. De nummers komen overeen. */
@AnalyzeClasses(
        packages = ArchitectureTest.BASE,
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    static final String BASE = "fact.it.registrationservice";
    private static final String CONTROLLER = BASE + ".controller";
    private static final String SERVICE = BASE + ".service";
    private static final String SERVICE_IMPL = BASE + ".service.impl";
    private static final String REPOSITORY = BASE + ".repository";
    private static final String MODEL = BASE + ".model";
    private static final String MAPPER = BASE + ".mapper";
    private static final String CLIENT = BASE + ".client";
    private static final String CONFIG = BASE + ".config";
    private static final String DTO = BASE + ".dto";

    private static final DescribedPredicate<JavaClass> ENUMS = describe("enums", JavaClass::isEnum);

    // Maven maakt ook van package-info.java een klasse; die tellen niet mee.
    private static final DescribedPredicate<JavaClass> REAL_CLASSES =
            describe(
                    "top level classes",
                    c -> c.isTopLevelClass() && !c.getSimpleName().equals("package-info"));

    @ArchTest
    static final ArchRule RULE_1_CONTROLLER_USES_ONLY_SERVICE_INTERFACES_AND_DTOS =
            classes()
                    .that()
                    .resideInAPackage(CONTROLLER)
                    .should()
                    .onlyDependOnClassesThat(
                            resideOutsideOfPackage(BASE + "..")
                                    .or(resideInAnyPackage(CONTROLLER, SERVICE, DTO))
                                    .or(resideInAPackage(MODEL).and(ENUMS)))
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_2_SERVICE_CONTAINS_ONLY_INTERFACES =
            classes()
                    .that()
                    .resideInAPackage(SERVICE)
                    .should()
                    .beInterfaces()
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_2_SERVICE_IMPL_IMPLEMENTS_SERVICE_INTERFACE =
            classes()
                    .that(REAL_CLASSES)
                    .and()
                    .resideInAPackage(SERVICE_IMPL)
                    .should()
                    .haveSimpleNameEndingWith("ServiceImpl")
                    .andShould()
                    .implement(resideInAPackage(SERVICE))
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_2_SERVICE_IMPLEMENTATIONS_RESIDE_IN_SERVICE_IMPL =
            classes()
                    .that()
                    .implement(resideInAPackage(SERVICE))
                    .should()
                    .resideInAPackage(SERVICE_IMPL)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_2_SERVICE_IMPL_NAMES_RESIDE_IN_SERVICE_IMPL =
            classes()
                    .that()
                    .haveSimpleNameEndingWith("ServiceImpl")
                    .should()
                    .resideInAPackage(SERVICE_IMPL)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_3_REPOSITORY_USED_ONLY_BY_SERVICE_IMPL_AND_CONFIG =
            classes()
                    .that()
                    .resideInAPackage(REPOSITORY)
                    .should()
                    .onlyHaveDependentClassesThat()
                    .resideInAnyPackage(REPOSITORY, SERVICE_IMPL, CONFIG)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_4_CLIENT_USED_ONLY_BY_SERVICE_IMPL =
            classes()
                    .that()
                    .resideInAPackage(CLIENT)
                    .should()
                    .onlyHaveDependentClassesThat()
                    .resideInAnyPackage(CLIENT, SERVICE_IMPL)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_4_MAPPER_USED_ONLY_BY_SERVICE_IMPL =
            classes()
                    .that()
                    .resideInAPackage(MAPPER)
                    .should()
                    .onlyHaveDependentClassesThat()
                    .resideInAnyPackage(MAPPER, SERVICE_IMPL)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_5_MAPPER_USES_NO_REPOSITORY_CLIENT_OR_SERVICE =
            noClasses()
                    .that()
                    .resideInAPackage(MAPPER)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(REPOSITORY, CLIENT, SERVICE, SERVICE_IMPL)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_6_DTO_USES_ONLY_ENUMS_FROM_MODEL =
            noClasses()
                    .that()
                    .resideInAPackage(DTO)
                    .should()
                    .dependOnClassesThat(resideInAPackage(MODEL).and(DescribedPredicate.not(ENUMS)))
                    .allowEmptyShould(true);

    // Als tekst, want geen enkele service heeft zowel JPA als MongoDB.
    @ArchTest
    static final ArchRule RULE_7_ENTITIES_AND_DOCUMENTS_RESIDE_IN_MODEL =
            classes()
                    .that()
                    .areAnnotatedWith("jakarta.persistence.Entity")
                    .or()
                    .areAnnotatedWith("org.springframework.data.mongodb.core.mapping.Document")
                    .should()
                    .resideInAPackage(MODEL)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_8_NO_FIELD_INJECTION =
            noFields().should().beAnnotatedWith(Autowired.class).allowEmptyShould(true);

    @ArchTest
    static final ArchRule RULE_9_CONTROLLER_NAMES = nameMatchesPackage("Controller", CONTROLLER);

    @ArchTest
    static final ArchRule RULE_9_REPOSITORY_NAMES = nameMatchesPackage("Repository", REPOSITORY);

    @ArchTest static final ArchRule RULE_9_CLIENT_NAMES = nameMatchesPackage("Client", CLIENT);

    @ArchTest static final ArchRule RULE_9_MAPPER_NAMES = nameMatchesPackage("Mapper", MAPPER);

    private static ArchRule nameMatchesPackage(String suffix, String packageName) {
        ArchRule classesInPackageHaveSuffix =
                classes()
                        .that(REAL_CLASSES)
                        .and()
                        .resideInAPackage(packageName)
                        .should()
                        .haveSimpleNameEndingWith(suffix)
                        .allowEmptyShould(true);
        ArchRule classesWithSuffixAreInPackage =
                classes()
                        .that(REAL_CLASSES)
                        .and()
                        .haveSimpleNameEndingWith(suffix)
                        .should()
                        .resideInAPackage(packageName)
                        .allowEmptyShould(true);
        return CompositeArchRule.of(classesInPackageHaveSuffix).and(classesWithSuffixAreInPackage);
    }
}
