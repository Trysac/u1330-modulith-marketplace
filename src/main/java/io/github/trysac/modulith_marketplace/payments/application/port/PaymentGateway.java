package io.github.trysac.modulith_marketplace.payments.application.port;

import io.github.trysac.modulith_marketplace.payments.domain.PaymentAuthorization;
import java.util.UUID;

/** Outbound port of the payments context to the payment provider. */
@FunctionalInterface
public interface PaymentGateway {

  /**
   * Requests an authorisation.
   *
   * @param orderId the order that is paid, never {@code null}
   * @param amountInCents the amount in cents, never negative
   * @return the outcome of the request, never {@code null}
   */
  PaymentAuthorization authorize(UUID orderId, long amountInCents);
}
