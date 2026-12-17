package io.github.trysac.modulith_marketplace.payments;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Integration event published when the payment of an order was declined.
 *
 * @param orderId the order whose payment failed
 * @param amountInCents the declined amount in cents
 * @param reason why the payment failed
 * @param settledAt the instant the payment was declined
 */
public record PaymentFailed(UUID orderId, long amountInCents, String reason, Instant settledAt)
    implements PaymentEvent {

  /** The maximum length of a failure reason. */
  public static final int MAX_REASON_LENGTH = 200;

  /** Validates the values. */
  public PaymentFailed {
    Objects.requireNonNull(orderId, "orderId");
    Objects.requireNonNull(reason, "reason");
    Objects.requireNonNull(settledAt, "settledAt");
    if (amountInCents < 0) {
      throw new IllegalArgumentException("amountInCents must not be negative");
    }
    if (reason.isBlank()) {
      throw new IllegalArgumentException("reason must not be blank");
    }
    if (reason.length() > MAX_REASON_LENGTH) {
      throw new IllegalArgumentException("reason exceeds " + MAX_REASON_LENGTH + " characters");
    }
  }
}
