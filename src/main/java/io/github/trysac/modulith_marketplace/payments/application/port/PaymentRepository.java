package io.github.trysac.modulith_marketplace.payments.application.port;

import io.github.trysac.modulith_marketplace.payments.domain.Payment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Outbound port of the payments context used to persist payment attempts. */
public interface PaymentRepository {

  /**
   * Stores a payment, replacing any previous attempt for the same order.
   *
   * @param payment the payment to store, never {@code null}
   * @return the stored payment
   */
  Payment save(Payment payment);

  /**
   * Looks the payment of an order up.
   *
   * @param orderId the order identifier, never {@code null}
   * @return the payment when it exists
   */
  Optional<Payment> findByOrderId(UUID orderId);

  /**
   * Lists every stored payment.
   *
   * @return the payments in insertion order
   */
  List<Payment> findAll();
}
