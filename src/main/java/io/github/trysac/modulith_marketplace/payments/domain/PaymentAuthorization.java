package io.github.trysac.modulith_marketplace.payments.domain;

import java.util.Objects;

/**
 * The outcome of an authorisation request against the payment gateway.
 *
 * <p>The interface is sealed: only the two outcomes a gateway can report exist, so callers match
 * them exhaustively.
 */
public sealed interface PaymentAuthorization
    permits PaymentAuthorization.Approved, PaymentAuthorization.Declined {

  /**
   * The payment was authorised.
   *
   * @param reference the reference of the authorisation
   */
  record Approved(String reference) implements PaymentAuthorization {

    /** Validates the reference. */
    public Approved {
      Objects.requireNonNull(reference, "reference");
      if (reference.isBlank()) {
        throw new IllegalArgumentException("reference must not be blank");
      }
    }
  }

  /**
   * The payment was declined.
   *
   * @param reason why the authorisation failed
   */
  record Declined(String reason) implements PaymentAuthorization {

    /** Validates the reason. */
    public Declined {
      Objects.requireNonNull(reason, "reason");
      if (reason.isBlank()) {
        throw new IllegalArgumentException("reason must not be blank");
      }
    }
  }
}
