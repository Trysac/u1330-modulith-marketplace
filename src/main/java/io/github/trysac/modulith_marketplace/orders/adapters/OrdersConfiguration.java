package io.github.trysac.modulith_marketplace.orders.adapters;

import io.github.trysac.modulith_marketplace.catalog.Catalog;
import io.github.trysac.modulith_marketplace.orders.Ordering;
import io.github.trysac.modulith_marketplace.orders.application.OrderingService;
import io.github.trysac.modulith_marketplace.orders.application.port.EventPublisher;
import io.github.trysac.modulith_marketplace.orders.application.port.OrderRepository;
import java.time.Clock;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the orders context. */
@Configuration(proxyBeanMethods = false)
public class OrdersConfiguration {

  /** Creates the wiring of the orders context. */
  public OrdersConfiguration() {}

  /**
   * The in-memory order repository.
   *
   * @return the adapter
   */
  @Bean
  OrderRepository orderRepository() {
    return new InMemoryOrderRepository();
  }

  @Bean
  EventPublisher orderEventPublisher(ApplicationEventPublisher publisher) {
    return publisher::publishEvent;
  }

  /**
   * The orders use cases, exposed as the module API.
   *
   * @param orders the order repository
   * @param catalog the catalog API of the catalog context
   * @param events the event port
   * @return the module API
   */
  @Bean
  Ordering ordering(OrderRepository orders, Catalog catalog, EventPublisher events) {
    return new OrderingService(orders, catalog, events, Clock.systemUTC());
  }
}
