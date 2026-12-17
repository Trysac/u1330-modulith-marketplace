package io.github.trysac.modulith_marketplace.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.modulith_marketplace.NoopTransactionManager;
import io.github.trysac.modulith_marketplace.catalog.Catalog;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.TestConstructor;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Scenario of the {@code orders} context: placing an order publishes {@code OrderPlaced}.
 *
 * <p>The test lives inside the orders module and includes the catalog module, so the module
 * boundaries verified by Spring Modulith hold for the test classes too. The {@link Scenario} is
 * injected by Spring Modulith's own parameter resolver.
 */
@ApplicationModuleTest(extraIncludes = "catalog")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class OrderPlacedScenarioTest {

  private final Catalog catalog;
  private final Ordering ordering;

  OrderPlacedScenarioTest(Catalog catalog, Ordering ordering) {
    this.catalog = catalog;
    this.ordering = ordering;
  }

  @Test
  void placingAnOrderPublishesOrderPlaced(Scenario scenario) {
    UUID productId = catalog.add("Mechanical keyboard", 12_500L, 5);
    AtomicReference<UUID> placed = new AtomicReference<>();

    scenario
        .stimulate(() -> placed.set(ordering.place(productId, 2)))
        .andWaitForEventOfType(OrderPlaced.class)
        .toArriveAndVerify(
            event -> {
              assertEquals(placed.get(), event.orderId());
              assertEquals(productId, event.productId());
              assertEquals(2, event.quantity());
              assertEquals(25_000L, event.amountInCents());
            });
  }

  @Test
  void anOrderForAProductWithStockZeroIsRejected() {
    UUID productId = catalog.add("Sold out", 1_000L, 0);

    OutOfStockException error =
        assertThrows(OutOfStockException.class, () -> ordering.place(productId, 1));

    assertEquals(OutOfStockException.CODE, error.code());
    assertEquals(productId, error.productId());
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
