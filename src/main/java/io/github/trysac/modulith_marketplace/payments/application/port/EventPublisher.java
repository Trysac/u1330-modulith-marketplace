package io.github.trysac.modulith_marketplace.payments.application.port;

/** Outbound port the payments use cases use to publish integration events. */
@FunctionalInterface
public interface EventPublisher {

  /**
   * Publishes an event to the other modules.
   *
   * @param event the event payload, never {@code null}
   */
  void publish(Object event);
}
