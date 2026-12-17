package io.github.trysac.modulith_marketplace.orders.application.port;

import io.github.trysac.modulith_marketplace.orders.domain.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
   * Lists every stored order.
   *
   * @return the orders in insertion order
   */
  List<Order> findAll();
}
