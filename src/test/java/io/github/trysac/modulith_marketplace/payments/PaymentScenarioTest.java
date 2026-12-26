package io.github.trysac.modulith_marketplace.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.trysac.modulith_marketplace.NoopTransactionManager;
import io.github.trysac.modulith_marketplace.catalog.Catalog;
import io.github.trysac.modulith_marketplace.orders.Ordering;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.TestConstructor;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Scenarios of the {@code payments} context: a placed order is paid or declined.
 *
 * <p>The test lives inside the payments module and includes the catalog and orders modules, so the
 * module boundaries verified by Spring Modulith hold for the test classes too. The {@link Scenario}
 * is injected by Spring Modulith's own parameter resolver.
 */
@ApplicationModuleTest(extraIncludes = {"catalog", "orders"})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class PaymentScenarioTest {

  private final Catalog catalog;
  private final Ordering ordering;

  PaymentScenarioTest(Catalog catalog, Ordering ordering) {
    this.catalog = catalog;
    this.ordering = ordering;
  }

  @Test
  void anAffordableOrderIsPaid(Scenario scenario) {
    UUID productId = catalog.add("Notebook", 2_000L, 10);

    scenario
        .stimulate(() -> ordering.place(productId, 2))
        .andWaitForEventOfType(PaymentCompleted.class)
        .toArriveAndVerify(event -> assertEquals(4_000L, event.amountInCents()));
  }

  @Test
  void anExpensiveOrderIsDeclined(Scenario scenario) {
    UUID productId = catalog.add("Workstation", 60_000L, 5);

    scenario
        .stimulate(() -> ordering.place(productId, 2))
        .andWaitForEventOfType(PaymentFailed.class)
        .toArriveAndVerify(event -> assertEquals(120_000L, event.amountInCents()));
  }

  @Test
  void theOrderFollowsItsPaymentAndADeclinedOneReturnsTheStock() {
    UUID cheap = catalog.add("Notebook", 2_000L, 10);
    UUID expensive = catalog.add("Workstation", 60_000L, 5);

    UUID paid = ordering.place(cheap, 2);
    UUID declined = ordering.place(expensive, 2);

    assertEquals("PAID", ordering.find(paid).orElseThrow().status());
    assertEquals(8, catalog.find(cheap).orElseThrow().stock());
    assertEquals("CANCELLED", ordering.find(declined).orElseThrow().status());
    assertEquals(5, catalog.find(expensive).orElseThrow().stock());
  }

  /** The {@link Scenario} needs a transaction template; the marketplace stores nothing durable. */
  @TestConfiguration
  static class TransactionConfiguration {

    @Bean
    TransactionTemplate transactionTemplate() {
      return new TransactionTemplate(new NoopTransactionManager());
    }
  }
}
