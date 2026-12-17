package io.github.trysac.modulith_marketplace.payments.adapters;

import io.github.trysac.modulith_marketplace.orders.OrderPlaced;
import io.github.trysac.modulith_marketplace.payments.application.PaymentService;
import java.util.Objects;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Inbound adapter that turns an {@link OrderPlaced} integration event into a payment attempt. */
@Component
public class OrderPlacedListener {

  private final PaymentService payments;

  /**
   * Creates the listener.
   *
   * @param payments the payments use cases, never {@code null}
   */
  public OrderPlacedListener(PaymentService payments) {
    this.payments = Objects.requireNonNull(payments, "payments");
  }

  /**
   * Handles the event published by the orders context.
   *
   * @param orderPlaced the event, never {@code null}
   */
  @EventListener
  public void onOrderPlaced(OrderPlaced orderPlaced) {
    payments.handle(orderPlaced);
  }
}
