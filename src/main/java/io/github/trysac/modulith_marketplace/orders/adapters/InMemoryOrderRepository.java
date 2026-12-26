package io.github.trysac.modulith_marketplace.orders.adapters;

import io.github.trysac.modulith_marketplace.orders.application.port.OrderRepository;
import io.github.trysac.modulith_marketplace.orders.domain.Order;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

/** In-memory {@link OrderRepository} adapter of the orders context. */
public final class InMemoryOrderRepository implements OrderRepository {

  /** The maximum number of stored orders. */
  private static final int MAX_ENTRIES = 10_000;

  private final LinkedHashMap<UUID, Order> orders =
      new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<UUID, Order> eldest) {
          return size() > MAX_ENTRIES;
        }
      };

  /** Creates an empty repository. */
  public InMemoryOrderRepository() {}

  @Override
  public synchronized Order save(Order order) {
    Objects.requireNonNull(order, "order");
    orders.put(order.id(), order);
    return order;
  }

  @Override
  public synchronized Optional<Order> findById(UUID orderId) {
    Objects.requireNonNull(orderId, "orderId");
    return Optional.ofNullable(orders.get(orderId));
  }

  @Override
  public synchronized Optional<Order> getAndUpdate(UUID orderId, UnaryOperator<Order> change) {
    Optional<Order> previous = findById(orderId);
    previous.map(change).ifPresent(this::save);
    return previous;
  }

  @Override
  public synchronized List<Order> findAll() {
    return List.copyOf(orders.values());
  }
}
