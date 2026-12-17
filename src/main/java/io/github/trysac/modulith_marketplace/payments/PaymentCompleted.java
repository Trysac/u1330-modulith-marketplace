package io.github.trysac.modulith_marketplace.payments;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Integration event published when the payment of an order was authorised.
 *
 * @param orderId the paid order
 * @param amountInCents the authorised amount in cents
 * @param settledAt the instant the payment was authorised
 */
public record PaymentCompleted(UUID orderId, long amountInCents, Instant settledAt)
    implements PaymentEvent {

  /** Validates the values. */
  public PaymentCompleted {
    Objects.requireNonNull(orderId, "orderId");
    Objects.requireNonNull(settledAt, "settledAt");
    if (amountInCents < 0) {
      throw new IllegalArgumentException("amountInCents must not be negative");
    }
  }
}
