package io.github.trysac.modulith_marketplace.payments.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * The payment aggregate of the payments context.
 *
 * <p>A payment belongs to exactly one order and stays immutable: the application service of the
 * module raises the {@code PaymentCompleted} or {@code PaymentFailed} integration event.
 *
 * @param orderId the order that is paid
 * @param amountInCents the amount in cents, never negative
 */
public record Payment(UUID orderId, long amountInCents) {

  /**
   * Validates the values.
   *
   * @throws IllegalArgumentException when a value violates an invariant
   */
  public Payment {
    Objects.requireNonNull(orderId, "orderId");
    if (amountInCents < 0) {
      throw new IllegalArgumentException("amountInCents must not be negative");
    }
  }
}
