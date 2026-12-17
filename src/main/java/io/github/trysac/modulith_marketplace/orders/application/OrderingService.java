package io.github.trysac.modulith_marketplace.orders.application;

import io.github.trysac.modulith_marketplace.catalog.Catalog;
import io.github.trysac.modulith_marketplace.catalog.CatalogProduct;
import io.github.trysac.modulith_marketplace.orders.OrderPlaced;
import io.github.trysac.modulith_marketplace.orders.Ordering;
import io.github.trysac.modulith_marketplace.orders.OutOfStockException;
import io.github.trysac.modulith_marketplace.orders.application.port.EventPublisher;
import io.github.trysac.modulith_marketplace.orders.application.port.OrderRepository;
import io.github.trysac.modulith_marketplace.orders.domain.Order;
import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Use cases of the orders context.
 *
 * <p>The class is framework free and reads stock only through the {@link Catalog} API of the
 * catalog module.
 */
public final class OrderingService implements Ordering {

  private final OrderRepository orders;
  private final Catalog catalog;
  private final EventPublisher events;
  private final Clock clock;

  /**
   * Creates the service.
   *
   * @param orders the order repository, never {@code null}
   * @param catalog the catalog API, never {@code null}
   * @param events the outbound event port, never {@code null}
   * @param clock the clock used to timestamp the events, never {@code null}
   */
  public OrderingService(
      OrderRepository orders, Catalog catalog, EventPublisher events, Clock clock) {
    this.orders = Objects.requireNonNull(orders, "orders");
    this.catalog = Objects.requireNonNull(catalog, "catalog");
    this.events = Objects.requireNonNull(events, "events");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public UUID place(UUID productId, int quantity) {
    Objects.requireNonNull(productId, "productId");
    if (quantity < 1) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    Optional<CatalogProduct> found = catalog.find(productId);
    CatalogProduct product =
        found.orElseThrow(() -> new IllegalArgumentException("unknown product " + productId));
    if (!catalog.reserve(productId, quantity)) {
      throw new OutOfStockException(productId, quantity);
    }
    long amountInCents = Math.multiplyExact(product.priceInCents(), (long) quantity);
    Order order =
        Order.place(UUID.randomUUID(), productId, quantity, amountInCents, clock.instant());
    orders.save(order);
    events.publish(
        new OrderPlaced(
            order.id(),
            order.productId(),
            order.quantity(),
            order.amountInCents(),
            order.placedAt()));
    return order.id();
  }
}
