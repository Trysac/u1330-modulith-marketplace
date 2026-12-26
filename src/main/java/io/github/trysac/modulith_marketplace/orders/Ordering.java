package io.github.trysac.modulith_marketplace.orders;

import java.util.Optional;
import java.util.UUID;

/** Public API of the {@code orders} bounded context. */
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

  /**
   * Looks an order up.
   *
   * @param orderId the order identifier, never {@code null}
   * @return the order when it exists
   */
  Optional<OrderView> find(UUID orderId);

  /**
   * Marks an order as paid. Repeating the call has no effect.
   *
   * @param orderId the order identifier, never {@code null}
   * @throws IllegalArgumentException when the order does not exist
   * @throws IllegalStateException when the order was cancelled
   */
  void confirm(UUID orderId);

  /**
   * Cancels an order and returns its units to the catalog. Repeating the call has no effect.
   *
   * @param orderId the order identifier, never {@code null}
   * @throws IllegalArgumentException when the order does not exist
   * @throws IllegalStateException when the order was paid
   */
  void cancel(UUID orderId);
}
