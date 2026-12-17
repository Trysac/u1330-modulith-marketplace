package io.github.trysac.modulith_marketplace.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.modulith_marketplace.orders.OrderPlaced;
import io.github.trysac.modulith_marketplace.payments.adapters.InMemoryPaymentRepository;
import io.github.trysac.modulith_marketplace.payments.adapters.OrderPlacedListener;
import io.github.trysac.modulith_marketplace.payments.application.PaymentService;
import io.github.trysac.modulith_marketplace.payments.application.port.EventPublisher;
import io.github.trysac.modulith_marketplace.payments.domain.Payment;
import io.github.trysac.modulith_marketplace.payments.domain.PaymentAuthorization;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PaymentsModuleTest {

  private static final Instant NOW = Instant.parse("2024-05-01T10:15:30Z");
  private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
  private static final UUID ORDER_ID = UUID.fromString("00000000-0000-0000-0000-000000000004");
  private static final UUID PRODUCT_ID = UUID.fromString("00000000-0000-0000-0000-000000000005");

  @Test
  void paymentValidatesItsInvariants() {
    Payment payment = new Payment(ORDER_ID, 12_500L);
    assertEquals(ORDER_ID, payment.orderId());

    assertThrows(NullPointerException.class, () -> new Payment(null, 1));
    assertThrows(IllegalArgumentException.class, () -> new Payment(ORDER_ID, -1));
  }

  @Test
  void paymentEventsValidateTheirInvariants() {
    String tooLong = "x".repeat(PaymentFailed.MAX_REASON_LENGTH + 1);

    assertThrows(NullPointerException.class, () -> new PaymentCompleted(null, 1, NOW));
    assertThrows(NullPointerException.class, () -> new PaymentCompleted(ORDER_ID, 1, null));
    assertThrows(IllegalArgumentException.class, () -> new PaymentCompleted(ORDER_ID, -1, NOW));
    assertThrows(NullPointerException.class, () -> new PaymentFailed(null, 1, "r", NOW));
    assertThrows(NullPointerException.class, () -> new PaymentFailed(ORDER_ID, 1, null, NOW));
    assertThrows(NullPointerException.class, () -> new PaymentFailed(ORDER_ID, 1, "r", null));
    assertThrows(IllegalArgumentException.class, () -> new PaymentFailed(ORDER_ID, -1, "r", NOW));
    assertThrows(IllegalArgumentException.class, () -> new PaymentFailed(ORDER_ID, 1, " ", NOW));
    assertThrows(
        IllegalArgumentException.class, () -> new PaymentFailed(ORDER_ID, 1, tooLong, NOW));
  }

  @Test
  void paymentEventsAreSealed() {
    PaymentEvent event = new PaymentCompleted(ORDER_ID, 12_500L, NOW);

    assertTrue(PaymentEvent.class.isSealed());
    assertInstanceOf(PaymentCompleted.class, event);
  }

  @Test
  void paymentAuthorizationValidatesItsInvariants() {
    assertEquals("ref", new PaymentAuthorization.Approved("ref").reference());
    assertEquals("declined", new PaymentAuthorization.Declined("declined").reason());

    assertThrows(NullPointerException.class, () -> new PaymentAuthorization.Approved(null));
    assertThrows(IllegalArgumentException.class, () -> new PaymentAuthorization.Approved(" "));
    assertThrows(NullPointerException.class, () -> new PaymentAuthorization.Declined(null));
    assertThrows(IllegalArgumentException.class, () -> new PaymentAuthorization.Declined(" "));
  }

  @Test
  void anAuthorisedPaymentPublishesPaymentCompleted() {
    RecordingPublisher events = new RecordingPublisher();
    InMemoryPaymentRepository payments = new InMemoryPaymentRepository();
    PaymentService service =
        new PaymentService(
            payments, (orderId, amount) -> new PaymentAuthorization.Approved("ok"), events, CLOCK);

    service.handle(orderPlaced());

    assertEquals(1, payments.findAll().size());
    PaymentCompleted event = assertInstanceOf(PaymentCompleted.class, events.published().get(0));
    assertEquals(ORDER_ID, event.orderId());
    assertEquals(25_000L, event.amountInCents());
    assertEquals(NOW, event.settledAt());
  }

  @Test
  void aDeclinedPaymentPublishesPaymentFailed() {
    RecordingPublisher events = new RecordingPublisher();
    PaymentService service =
        new PaymentService(
            new InMemoryPaymentRepository(),
            (orderId, amount) -> new PaymentAuthorization.Declined("insufficient funds"),
            events,
            CLOCK);

    service.handle(orderPlaced());

    PaymentFailed event = assertInstanceOf(PaymentFailed.class, events.published().get(0));
    assertEquals(ORDER_ID, event.orderId());
    assertEquals("insufficient funds", event.reason());
    assertEquals(NOW, event.settledAt());
  }

  @Test
  void theListenerDelegatesToTheUseCase() {
    RecordingPublisher events = new RecordingPublisher();
    InMemoryPaymentRepository payments = new InMemoryPaymentRepository();
    PaymentService service =
        new PaymentService(
            payments, (orderId, amount) -> new PaymentAuthorization.Approved("ok"), events, CLOCK);

    new OrderPlacedListener(service).onOrderPlaced(orderPlaced());

    assertEquals(1, events.published().size());
    assertThrows(NullPointerException.class, () -> new OrderPlacedListener(null));
  }

  @Test
  void theServiceRejectsMissingEvents() {
    PaymentService service =
        new PaymentService(
            new InMemoryPaymentRepository(),
            (orderId, amount) -> new PaymentAuthorization.Approved("ok"),
            new RecordingPublisher(),
            CLOCK);

    assertThrows(NullPointerException.class, () -> service.handle(null));
  }

  @Test
  void inMemoryRepositoryStoresPayments() {
    InMemoryPaymentRepository repository = new InMemoryPaymentRepository();
    Payment payment = new Payment(ORDER_ID, 12_500L);

    assertEquals(payment, repository.save(payment));
    assertEquals(Optional.of(payment), repository.findByOrderId(ORDER_ID));
    assertEquals(List.of(payment), repository.findAll());
    assertFalse(repository.findByOrderId(UUID.randomUUID()).isPresent());
    assertThrows(NullPointerException.class, () -> repository.save(null));
  }

  private static OrderPlaced orderPlaced() {
    return new OrderPlaced(ORDER_ID, PRODUCT_ID, 2, 25_000L, NOW);
  }

  private static final class RecordingPublisher implements EventPublisher {

    private final List<Object> events = new ArrayList<>();

    @Override
    public void publish(Object event) {
      events.add(event);
    }

    List<Object> published() {
      return List.copyOf(events);
    }
  }
}
