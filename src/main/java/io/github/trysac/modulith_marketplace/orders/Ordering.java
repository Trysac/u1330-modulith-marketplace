package io.github.trysac.modulith_marketplace.orders;

import java.util.UUID;

/** Public API of the {@code orders} bounded context. */
@FunctionalInterface
public interface Ordering {

  /**
   * Places an order and publishes {@link OrderPlaced}.
   *
   * @param productId the ordered product, never {@code null}
   * @param quantity the number of units, must be positive
   * @return the identifier of the new order
   * @throws OutOfStockException when the catalog cannot reserve the requested quantity
   */
  UUID place(UUID productId, int quantity);
}
