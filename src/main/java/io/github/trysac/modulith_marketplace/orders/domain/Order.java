package io.github.trysac.modulith_marketplace.orders.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * The order aggregate of the orders context.
 *
 * <p>An order is immutable: {@link #place} validates the command and returns the aggregate. The
 * application service of the module raises the {@code OrderPlaced} integration event.
 *
 * @param id the order identifier
 * @param productId the ordered product
 * @param quantity the number of units, always positive
 * @param amountInCents the total amount in cents, never negative
 * @param placedAt the instant the order was placed
 */
public record Order(UUID id, UUID productId, int quantity, long amountInCents, Instant placedAt) {

  /**
   * Validates the values.
   *
   * @throws IllegalArgumentException when a value violates an invariant
   */
  public Order {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(productId, "productId");
    Objects.requireNonNull(placedAt, "placedAt");
    if (quantity < 1) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    if (amountInCents < 0) {
      throw new IllegalArgumentException("amountInCents must not be negative");
    }
  }

  /**
   * Creates a placed order.
   *
   * @param id the order identifier, never {@code null}
   * @param productId the ordered product, never {@code null}
   * @param quantity the number of units, must be positive
   * @param amountInCents the total amount in cents, never negative
   * @param placedAt the instant the order was placed, never {@code null}
   * @return the new aggregate
   */
  public static Order place(
      UUID id, UUID productId, int quantity, long amountInCents, Instant placedAt) {
    return new Order(id, productId, quantity, amountInCents, placedAt);
  }
}
