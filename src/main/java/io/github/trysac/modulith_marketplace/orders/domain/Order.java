package io.github.trysac.modulith_marketplace.orders.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * The order aggregate of the orders context.
 *
 * <p>An order is immutable: every method returns a new state. A placed order ends either paid or
 * cancelled, and repeating the change that ended it has no effect.
 *
 * @param id the order identifier
 * @param productId the ordered product
 * @param quantity the number of units, always positive
 * @param amountInCents the total amount in cents, never negative
 * @param placedAt the instant the order was placed
 * @param status the point of its life the order is at
 */
public record Order(
    UUID id, UUID productId, int quantity, long amountInCents, Instant placedAt, Status status) {

  /** The life of an order. */
  public enum Status {
    /** The stock is reserved and the payment is not settled yet. */
    PLACED,
    /** The payment was authorised. */
    PAID,
    /** The payment was declined and the stock went back to the catalog. */
    CANCELLED
  }

  /**
   * Validates the values.
   *
   * @throws IllegalArgumentException when a value violates an invariant
   */
  public Order {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(productId, "productId");
    Objects.requireNonNull(placedAt, "placedAt");
    Objects.requireNonNull(status, "status");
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
    return new Order(id, productId, quantity, amountInCents, placedAt, Status.PLACED);
  }

  /**
   * Marks the order as paid.
   *
   * @return the paid order
   * @throws IllegalStateException when the order was cancelled
   */
  public Order pay() {
    return end(Status.PAID);
  }

  /**
   * Cancels the order.
   *
   * @return the cancelled order
   * @throws IllegalStateException when the order was paid
   */
  public Order cancel() {
    return end(Status.CANCELLED);
  }

  private Order end(Status next) {
    if (status != Status.PLACED && status != next) {
      throw new IllegalStateException("order " + id + " is already " + status);
    }
    return new Order(id, productId, quantity, amountInCents, placedAt, next);
  }
}
