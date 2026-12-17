package io.github.trysac.modulith_marketplace.payments;

import java.time.Instant;
import java.util.UUID;

/**
 * Integration event published by the {@code payments} context.
 *
 * <p>The interface is sealed, so consumers match the two possible outcomes exhaustively.
 */
public sealed interface PaymentEvent permits PaymentCompleted, PaymentFailed {

  /**
   * Returns the order the payment belongs to.
   *
   * @return the order identifier, never {@code null}
   */
  UUID orderId();

  /**
   * Returns the instant the payment was settled.
   *
   * @return the settlement instant, never {@code null}
   */
  Instant settledAt();
}
