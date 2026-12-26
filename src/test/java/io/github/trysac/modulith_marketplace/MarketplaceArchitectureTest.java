package io.github.trysac.modulith_marketplace;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** Verifies the module boundaries and the hexagonal layering of every bounded context. */
class MarketplaceArchitectureTest {

  private static final String BASE_PACKAGE = "io.github.trysac.modulith_marketplace";
  private static final List<String> MODULES = List.of("catalog", "orders", "payments");
  private static final List<String> LAYERS = List.of("domain", "application", "adapters");
  private static final JavaClasses CLASSES =
      new ClassFileImporter()
          .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
          .importPackages(BASE_PACKAGE);

  @Test
  @SuppressWarnings("deprecation")
  void theApplicationHasExactlyThreeModules() {
    ApplicationModules modules = ApplicationModules.of(MarketplaceApplication.class);
    modules.verify();

    List<String> names = new ArrayList<>();
    modules.forEach(module -> names.add(module.getIdentifier().toString()));

    assertEquals(List.of("catalog", "orders", "payments"), names.stream().sorted().toList());
  }

  @Test
  void everyModuleHasTheThreeHexagonalPackages() {
    List<String> packages = new ArrayList<>();
    for (JavaClass javaClass : CLASSES) {
      packages.add(javaClass.getPackageName());
    }

    for (String module : MODULES) {
      for (String layer : LAYERS) {
        String expected = BASE_PACKAGE + "." + module + "." + layer;
        assertTrue(
            packages.stream()
                .anyMatch(name -> name.equals(expected) || name.startsWith(expected + ".")),
            "missing package " + expected);
      }
    }
  }

  @Test
  void domainDoesNotDependOnAnyFramework() {
    noClasses()
        .that()
        .resideInAPackage("..domain..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage("org.springframework..", "jakarta..", "org.slf4j..")
        .check(CLASSES);
  }

  @Test
  void domainDependsOnlyOnTheJdkAndItsOwnModule() {
    for (String module : MODULES) {
      classes()
          .that()
          .resideInAPackage(".." + module + ".domain..")
          .should()
          .onlyDependOnClassesThat()
          .resideInAnyPackage("java..", ".." + module + ".domain..")
          .check(CLASSES);
    }
  }

  @Test
  void domainIsIndependentOfTheOuterLayers() {
    noClasses()
        .that()
        .resideInAPackage("..domain..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage("..application..", "..adapters..")
        .check(CLASSES);
  }

  @Test
  void applicationDoesNotDependOnAdaptersOrFrameworks() {
    noClasses()
        .that()
        .resideInAPackage("..application..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage("..adapters..", "org.springframework..", "jakarta..")
        .check(CLASSES);
  }

  @Test
  void outboundPortsAreInterfaces() {
    classes()
        .that()
        .resideInAPackage("..application.port..")
        .should()
        .beInterfaces()
        .check(CLASSES);
  }
}
