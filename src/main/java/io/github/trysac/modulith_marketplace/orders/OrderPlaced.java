package io.github.trysac.modulith_marketplace.orders;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Integration event published by the {@code orders} context when an order has been placed.
 *
 * @param orderId the identifier of the new order
 * @param productId the ordered product
 * @param quantity the number of units
 * @param amountInCents the total amount in cents
 * @param placedAt the instant the order was placed
 */
public record OrderPlaced(
    UUID orderId, UUID productId, int quantity, long amountInCents, Instant placedAt) {

  /** Validates the values. */
  public OrderPlaced {
    Objects.requireNonNull(orderId, "orderId");
    Objects.requireNonNull(productId, "productId");
    Objects.requireNonNull(placedAt, "placedAt");
    if (quantity < 1) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    if (amountInCents < 0) {
      throw new IllegalArgumentException("amountInCents must not be negative");
    }
  }
}
