package io.github.trysac.modulith_marketplace.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.modulith_marketplace.catalog.Catalog;
import io.github.trysac.modulith_marketplace.catalog.CatalogProduct;
import io.github.trysac.modulith_marketplace.orders.adapters.InMemoryOrderRepository;
import io.github.trysac.modulith_marketplace.orders.application.OrderingService;
import io.github.trysac.modulith_marketplace.orders.application.port.EventPublisher;
import io.github.trysac.modulith_marketplace.orders.domain.Order;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrdersModuleTest {

  private static final Instant NOW = Instant.parse("2024-05-01T10:15:30Z");
  private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

  @Test
  void orderValidatesItsInvariants() {
    Order order = order();
    assertEquals(2, order.quantity());

    assertThrows(NullPointerException.class, () -> Order.place(null, UUID.randomUUID(), 1, 1, NOW));
    assertThrows(NullPointerException.class, () -> Order.place(UUID.randomUUID(), null, 1, 1, NOW));
    assertThrows(
        NullPointerException.class,
        () -> Order.place(UUID.randomUUID(), UUID.randomUUID(), 1, 1, null));
    assertThrows(
        IllegalArgumentException.class,
        () -> Order.place(UUID.randomUUID(), UUID.randomUUID(), 0, 1, NOW));
    assertThrows(
        IllegalArgumentException.class,
        () -> Order.place(UUID.randomUUID(), UUID.randomUUID(), 1, -1, NOW));
  }

  @Test
  void orderPlacedValidatesItsInvariants() {
    UUID orderId = UUID.randomUUID();
    UUID productId = UUID.randomUUID();
    assertThrows(NullPointerException.class, () -> new OrderPlaced(null, productId, 1, 1, NOW));
    assertThrows(NullPointerException.class, () -> new OrderPlaced(orderId, null, 1, 1, NOW));
    assertThrows(NullPointerException.class, () -> new OrderPlaced(orderId, productId, 1, 1, null));
    assertThrows(
        IllegalArgumentException.class, () -> new OrderPlaced(orderId, productId, 0, 1, NOW));
    assertThrows(
        IllegalArgumentException.class, () -> new OrderPlaced(orderId, productId, 1, -1, NOW));
  }

  @Test
  void outOfStockExceptionCarriesItsContext() {
    UUID productId = UUID.randomUUID();

    OutOfStockException error = new OutOfStockException(productId, 1);

    assertEquals(OutOfStockException.CODE, error.code());
    assertEquals(productId, error.productId());
    assertEquals(1, error.requestedQuantity());
    assertTrue(error.getMessage().contains(productId.toString()));
    assertThrows(NullPointerException.class, () -> new OutOfStockException(null, 1));
    assertThrows(IllegalArgumentException.class, () -> new OutOfStockException(productId, 0));
  }

  @Test
  void placingAnOrderStoresItAndPublishesOrderPlaced() {
    UUID productId = UUID.randomUUID();
    RecordingPublisher events = new RecordingPublisher();
    InMemoryOrderRepository orders = new InMemoryOrderRepository();
    OrderingService service =
        new OrderingService(orders, new StubCatalog(productId, 12_500L, 5), events, CLOCK);

    UUID orderId = service.place(productId, 2);

    assertEquals(1, orders.findAll().size());
    OrderPlaced event = (OrderPlaced) events.published().get(0);
    assertEquals(orderId, event.orderId());
    assertEquals(productId, event.productId());
    assertEquals(2, event.quantity());
    assertEquals(25_000L, event.amountInCents());
    assertEquals(NOW, event.placedAt());
  }

  @Test
  void anOrderForAProductWithStockZeroIsRejected() {
    UUID productId = UUID.randomUUID();
    RecordingPublisher events = new RecordingPublisher();
    OrderingService service =
        new OrderingService(
            new InMemoryOrderRepository(), new StubCatalog(productId, 12_500L, 0), events, CLOCK);

    OutOfStockException error =
        assertThrows(OutOfStockException.class, () -> service.place(productId, 1));

    assertEquals(OutOfStockException.CODE, error.code());
    assertEquals(productId, error.productId());
    assertTrue(events.published().isEmpty());
  }

  @Test
  void unknownProductsAndInvalidQuantitiesAreRejected() {
    UUID productId = UUID.randomUUID();
    RecordingPublisher events = new RecordingPublisher();
    OrderingService service =
        new OrderingService(
            new InMemoryOrderRepository(), new StubCatalog(productId, 12_500L, 5), events, CLOCK);

    assertThrows(NullPointerException.class, () -> service.place(null, 1));
    assertThrows(IllegalArgumentException.class, () -> service.place(productId, 0));
    assertThrows(IllegalArgumentException.class, () -> service.place(UUID.randomUUID(), 1));
    assertTrue(events.published().isEmpty());
  }

  @Test
  void aCancelledOrderReturnsItsUnitsOnlyOnce() {
    UUID productId = UUID.randomUUID();
    StubCatalog catalog = new StubCatalog(productId, 12_500L, 5);
    OrderingService service =
        new OrderingService(
            new InMemoryOrderRepository(), catalog, new RecordingPublisher(), CLOCK);
    UUID orderId = service.place(productId, 2);
    assertEquals(3, catalog.stock);

    service.cancel(orderId);
    service.cancel(orderId);

    assertEquals(5, catalog.stock);
    assertEquals("CANCELLED", service.find(orderId).orElseThrow().status());
    assertThrows(IllegalStateException.class, () -> service.confirm(orderId));
  }

  @Test
  void aPaidOrderCannotBeCancelled() {
    UUID productId = UUID.randomUUID();
    StubCatalog catalog = new StubCatalog(productId, 12_500L, 5);
    OrderingService service =
        new OrderingService(
            new InMemoryOrderRepository(), catalog, new RecordingPublisher(), CLOCK);
    UUID orderId = service.place(productId, 2);
    assertEquals("PLACED", service.find(orderId).orElseThrow().status());

    service.confirm(orderId);
    service.confirm(orderId);

    assertEquals("PAID", service.find(orderId).orElseThrow().status());
    assertThrows(IllegalStateException.class, () -> service.cancel(orderId));
    assertEquals(3, catalog.stock);
    assertThrows(IllegalArgumentException.class, () -> service.confirm(UUID.randomUUID()));
    assertThrows(IllegalArgumentException.class, () -> service.cancel(UUID.randomUUID()));
  }

  @Test
  void anAmountThatOverflowsLeavesNoUnitsReserved() {
    UUID productId = UUID.randomUUID();
    StubCatalog catalog = new StubCatalog(productId, Long.MAX_VALUE, 5);
    OrderingService service =
        new OrderingService(
            new InMemoryOrderRepository(), catalog, new RecordingPublisher(), CLOCK);

    assertThrows(ArithmeticException.class, () -> service.place(productId, 2));
    assertEquals(5, catalog.stock);
  }

  @Test
  void inMemoryRepositoryStoresOrders() {
    InMemoryOrderRepository repository = new InMemoryOrderRepository();
    Order order = order();

    assertEquals(order, repository.save(order));
    assertEquals(Optional.of(order), repository.findById(order.id()));
    assertEquals(List.of(order), repository.findAll());
    assertFalse(repository.findById(UUID.randomUUID()).isPresent());
    assertThrows(NullPointerException.class, () -> repository.save(null));
  }

  private static Order order() {
    return Order.place(
        UUID.fromString("00000000-0000-0000-0000-000000000002"),
        UUID.fromString("00000000-0000-0000-0000-000000000003"),
        2,
        25_000L,
        NOW);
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

  private static final class StubCatalog implements Catalog {

    private final UUID productId;
    private final long priceInCents;
    private int stock;

    StubCatalog(UUID productId, long priceInCents, int stock) {
      this.productId = productId;
      this.priceInCents = priceInCents;
      this.stock = stock;
    }

    @Override
    public UUID add(String name, long price, int quantity) {
      throw new UnsupportedOperationException("not part of this test");
    }

    @Override
    public Optional<CatalogProduct> find(UUID id) {
      if (!productId.equals(id)) {
        return Optional.empty();
      }
      return Optional.of(new CatalogProduct(productId, "stub", priceInCents, stock));
    }

    @Override
    public List<CatalogProduct> findAll() {
      return List.of(new CatalogProduct(productId, "stub", priceInCents, stock));
    }

    @Override
    public boolean reserve(UUID id, int quantity) {
      boolean enough = productId.equals(id) && quantity <= stock;
      if (enough) {
        stock -= quantity;
      }
      return enough;
    }

    @Override
    public void release(UUID id, int quantity) {
      stock += quantity;
    }
  }
}
