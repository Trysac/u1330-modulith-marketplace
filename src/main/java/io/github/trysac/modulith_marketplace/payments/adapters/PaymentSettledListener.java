package io.github.trysac.modulith_marketplace.payments.adapters;

import io.github.trysac.modulith_marketplace.orders.Ordering;
import io.github.trysac.modulith_marketplace.payments.PaymentCompleted;
import io.github.trysac.modulith_marketplace.payments.PaymentEvent;
import io.github.trysac.modulith_marketplace.payments.PaymentFailed;
import java.util.Objects;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Ends the order of a settled payment through the API of the orders context.
 *
 * <p>It lives here and not in {@code orders} because {@code payments} already depends on that
 * module: a listener on the other side would close a cycle between the two.
 */
@Component
public class PaymentSettledListener {

  private final Ordering ordering;

  /**
   * Creates the listener.
   *
   * @param ordering the API of the orders context, never {@code null}
   */
  public PaymentSettledListener(Ordering ordering) {
    this.ordering = Objects.requireNonNull(ordering, "ordering");
  }

  /**
   * Confirms the order when it was paid and cancels it when the payment was declined.
   *
   * @param event the event published by the payments use cases, never {@code null}
   */
  @EventListener
  public void onSettled(PaymentEvent event) {
    switch (event) {
      case PaymentCompleted completed -> ordering.confirm(completed.orderId());
      case PaymentFailed failed -> ordering.cancel(failed.orderId());
    }
  }
}
