package io.github.trysac.modulith_marketplace.orders.application.port;

import io.github.trysac.modulith_marketplace.orders.domain.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

/** Outbound port of the orders context used to persist orders. */
public interface OrderRepository {

  /**
   * Stores an order, replacing any previous state.
   *
   * @param order the order to store, never {@code null}
   * @return the stored order
   */
  Order save(Order order);

  /**
   * Looks an order up.
   *
   * @param orderId the order identifier, never {@code null}
   * @return the order when it exists
   */
  Optional<Order> findById(UUID orderId);

  /**
   * Changes one order. Two calls for the same order never see the same previous state.
   *
   * @param orderId the order identifier, never {@code null}
   * @param change gives the new state
   * @return the state before the change, or an empty value when the order does not exist
   */
  Optional<Order> getAndUpdate(UUID orderId, UnaryOperator<Order> change);

  /**
   * Lists every stored order.
   *
   * @return the orders in insertion order
   */
  List<Order> findAll();
}
