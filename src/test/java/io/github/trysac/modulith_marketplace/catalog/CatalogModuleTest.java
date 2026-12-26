package io.github.trysac.modulith_marketplace.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.modulith_marketplace.catalog.adapters.InMemoryProductRepository;
import io.github.trysac.modulith_marketplace.catalog.application.CatalogService;
import io.github.trysac.modulith_marketplace.catalog.application.port.ProductRepository;
import io.github.trysac.modulith_marketplace.catalog.domain.Product;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class CatalogModuleTest {

  private static final UUID PRODUCT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Test
  void productValidatesItsInvariants() {
    Product product = product();
    assertEquals("Mechanical keyboard", product.name());
    String tooLong = "x".repeat(Product.MAX_NAME_LENGTH + 1);

    assertThrows(NullPointerException.class, () -> new Product(null, "kbd", 1, 1));
    assertThrows(NullPointerException.class, () -> new Product(PRODUCT_ID, null, 1, 1));
    assertThrows(IllegalArgumentException.class, () -> new Product(PRODUCT_ID, " ", 1, 1));
    assertThrows(IllegalArgumentException.class, () -> new Product(PRODUCT_ID, tooLong, 1, 1));
    assertThrows(IllegalArgumentException.class, () -> new Product(PRODUCT_ID, "kbd", -1, 1));
    assertThrows(IllegalArgumentException.class, () -> new Product(PRODUCT_ID, "kbd", 1, -1));
  }

  @Test
  void productReservesStockImmutably() {
    Product product = product();

    Product reserved = product.reserve(2).orElseThrow();

    assertEquals(3, reserved.stock());
    assertEquals(5, product.stock());
    assertFalse(product.reserve(6).isPresent());
    assertThrows(IllegalArgumentException.class, () -> product.reserve(0));
  }

  @Test
  void catalogProductValidatesItsInvariants() {
    CatalogProduct product = new CatalogProduct(PRODUCT_ID, "Mechanical keyboard", 12_500L, 5);
    assertEquals("Mechanical keyboard", product.name());
    String tooLong = "x".repeat(CatalogProduct.MAX_NAME_LENGTH + 1);

    assertThrows(NullPointerException.class, () -> new CatalogProduct(null, "kbd", 1, 1));
    assertThrows(NullPointerException.class, () -> new CatalogProduct(PRODUCT_ID, null, 1, 1));
    assertThrows(IllegalArgumentException.class, () -> new CatalogProduct(PRODUCT_ID, " ", 1, 1));
    assertThrows(
        IllegalArgumentException.class, () -> new CatalogProduct(PRODUCT_ID, tooLong, 1, 1));
    assertThrows(IllegalArgumentException.class, () -> new CatalogProduct(PRODUCT_ID, "k", -1, 1));
    assertThrows(IllegalArgumentException.class, () -> new CatalogProduct(PRODUCT_ID, "k", 1, -1));
  }

  @Test
  void catalogAddsAndFindsProducts() {
    CatalogService service = new CatalogService(new FakeProductRepository());

    UUID productId = service.add("Mechanical keyboard", 12_500L, 5);

    CatalogProduct product = service.find(productId).orElseThrow();
    assertEquals("Mechanical keyboard", product.name());
    assertEquals(12_500L, product.priceInCents());
    assertEquals(5, product.stock());
    assertEquals(1, service.findAll().size());
    assertFalse(service.find(UUID.randomUUID()).isPresent());
  }

  @Test
  void catalogReservesStock() {
    CatalogService service = new CatalogService(new FakeProductRepository());
    UUID productId = service.add("Mechanical keyboard", 12_500L, 5);

    assertTrue(service.reserve(productId, 2));
    assertEquals(3, service.find(productId).orElseThrow().stock());
    assertFalse(service.reserve(productId, 4));
    assertFalse(service.reserve(UUID.randomUUID(), 1));
    assertThrows(IllegalArgumentException.class, () -> service.reserve(productId, 0));
  }

  @Test
  void inMemoryRepositoryStoresProducts() {
    InMemoryProductRepository repository = new InMemoryProductRepository();
    Product product = product();

    assertEquals(product, repository.save(product));
    assertEquals(Optional.of(product), repository.findById(PRODUCT_ID));
    assertEquals(List.of(product), repository.findAll());
    assertFalse(repository.findById(UUID.randomUUID()).isPresent());
    assertThrows(NullPointerException.class, () -> repository.save(null));
  }

  private static Product product() {
    return new Product(PRODUCT_ID, "Mechanical keyboard", 12_500L, 5);
  }

  private static final class FakeProductRepository implements ProductRepository {

    private final Map<UUID, Product> products = new LinkedHashMap<>();

    @Override
    public Product save(Product product) {
      products.put(product.id(), product);
      return product;
    }

    @Override
    public Optional<Product> findById(UUID productId) {
      return Optional.ofNullable(products.get(productId));
    }

    @Override
    public Optional<Product> update(UUID productId, Function<Product, Optional<Product>> change) {
      return findById(productId).flatMap(change).map(this::save);
    }

    @Override
    public List<Product> findAll() {
      return List.copyOf(products.values());
    }
  }

  @Test
  void releasedUnitsGoBackToTheStock() {
    CatalogService service = new CatalogService(new InMemoryProductRepository());
    UUID productId = service.add("Notebook", 2_000L, 3);
    assertTrue(service.reserve(productId, 3));

    service.release(productId, 2);

    assertEquals(2, service.find(productId).orElseThrow().stock());
    assertThrows(IllegalArgumentException.class, () -> service.release(productId, 0));
    assertThrows(IllegalArgumentException.class, () -> service.release(UUID.randomUUID(), 1));
    assertThrows(ArithmeticException.class, () -> service.release(productId, Integer.MAX_VALUE));
  }

  @Test
  void concurrentReservationsNeverSellTheSameUnitTwice() throws Exception {
    CatalogService service = new CatalogService(new InMemoryProductRepository());
    int stock = 5_000;
    UUID productId = service.add("Notebook", 2_000L, stock);
    AtomicInteger sold = new AtomicInteger();
    Callable<Void> buyer =
        () -> {
          for (int i = 0; i < 2_000; i++) {
            if (service.reserve(productId, 1)) {
              sold.incrementAndGet();
            }
          }
          return null;
        };
    try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
      for (Future<Void> done : pool.invokeAll(Collections.nCopies(8, buyer))) {
        done.get();
      }
    }

    assertEquals(stock, sold.get());
    assertEquals(0, service.find(productId).orElseThrow().stock());
  }
}
