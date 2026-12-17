package io.github.trysac.modulith_marketplace.payments.adapters;

import io.github.trysac.modulith_marketplace.payments.application.PaymentService;
import io.github.trysac.modulith_marketplace.payments.application.port.EventPublisher;
import io.github.trysac.modulith_marketplace.payments.application.port.PaymentGateway;
import io.github.trysac.modulith_marketplace.payments.application.port.PaymentRepository;
import io.github.trysac.modulith_marketplace.payments.domain.PaymentAuthorization;
import java.time.Clock;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the payments context. */
@Configuration(proxyBeanMethods = false)
public class PaymentsConfiguration {

  /** Creates the wiring of the payments context. */
  public PaymentsConfiguration() {}

  /** The highest amount the simulated gateway authorises, in cents. */
  public static final long AUTHORIZATION_LIMIT_IN_CENTS = 100_000L;

  /**
   * The in-memory payment repository.
   *
   * @return the adapter
   */
  @Bean
  PaymentRepository paymentRepository() {
    return new InMemoryPaymentRepository();
  }

  /**
   * Publishes integration events through Spring's application event infrastructure.
   *
   * @param publisher the Spring event publisher, never {@code null}
   * @return the outbound port used by the payments use cases
   */
  @Bean
  EventPublisher paymentEventPublisher(ApplicationEventPublisher publisher) {
    return publisher::publishEvent;
  }

  /**
   * The payments use cases.
   *
   * @param payments the payment repository
   * @param gateway the payment gateway
   * @param events the event port
   * @return the service
   */
  @Bean
  PaymentService paymentService(
      PaymentRepository payments, PaymentGateway gateway, EventPublisher events) {
    return new PaymentService(payments, gateway, events, Clock.systemUTC());
  }

  /**
   * A deterministic gateway that declines every amount above {@link #AUTHORIZATION_LIMIT_IN_CENTS}.
   *
   * @return the gateway adapter
   */
  @Bean
  PaymentGateway paymentGateway() {
    return (orderId, amountInCents) -> {
      if (amountInCents <= AUTHORIZATION_LIMIT_IN_CENTS) {
        return new PaymentAuthorization.Approved("simulated-" + orderId);
      }
      return new PaymentAuthorization.Declined("amount exceeds the simulated limit");
    };
  }
}
