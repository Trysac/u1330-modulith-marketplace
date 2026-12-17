package io.github.trysac.modulith_marketplace.payments.application;

import io.github.trysac.modulith_marketplace.orders.OrderPlaced;
import io.github.trysac.modulith_marketplace.payments.PaymentCompleted;
import io.github.trysac.modulith_marketplace.payments.PaymentEvent;
import io.github.trysac.modulith_marketplace.payments.PaymentFailed;
import io.github.trysac.modulith_marketplace.payments.application.port.EventPublisher;
import io.github.trysac.modulith_marketplace.payments.application.port.PaymentGateway;
import io.github.trysac.modulith_marketplace.payments.application.port.PaymentRepository;
import io.github.trysac.modulith_marketplace.payments.domain.Payment;
import io.github.trysac.modulith_marketplace.payments.domain.PaymentAuthorization;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

/**
 * Use cases of the payments context.
 *
 * <p>The service reacts to {@link OrderPlaced}, asks the gateway for an authorisation and publishes
 * either {@link PaymentCompleted} or {@link PaymentFailed}.
 */
public final class PaymentService {

  private final PaymentRepository payments;
  private final PaymentGateway gateway;
  private final EventPublisher events;
  private final Clock clock;

  /**
   * Creates the service.
   *
   * @param payments the payment repository, never {@code null}
   * @param gateway the payment gateway port, never {@code null}
   * @param events the outbound event port, never {@code null}
   * @param clock the clock used to timestamp the events, never {@code null}
   */
  public PaymentService(
      PaymentRepository payments, PaymentGateway gateway, EventPublisher events, Clock clock) {
    this.payments = Objects.requireNonNull(payments, "payments");
    this.gateway = Objects.requireNonNull(gateway, "gateway");
    this.events = Objects.requireNonNull(events, "events");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  /**
   * Processes a placed order.
   *
   * @param orderPlaced the event published by the orders context, never {@code null}
   */
  public void handle(OrderPlaced orderPlaced) {
    Objects.requireNonNull(orderPlaced, "orderPlaced");
    Payment payment = new Payment(orderPlaced.orderId(), orderPlaced.amountInCents());
    payments.save(payment);
    PaymentAuthorization authorization =
        gateway.authorize(orderPlaced.orderId(), orderPlaced.amountInCents());
    Instant now = clock.instant();
    PaymentEvent event =
        switch (authorization) {
          case PaymentAuthorization.Approved approved ->
              new PaymentCompleted(orderPlaced.orderId(), orderPlaced.amountInCents(), now);
          case PaymentAuthorization.Declined declined ->
              new PaymentFailed(
                  orderPlaced.orderId(), orderPlaced.amountInCents(), declined.reason(), now);
        };
    events.publish(event);
  }
}
