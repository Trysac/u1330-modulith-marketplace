package io.github.trysac.modulith_marketplace.catalog.adapters;

import io.github.trysac.modulith_marketplace.catalog.application.port.ProductRepository;
import io.github.trysac.modulith_marketplace.catalog.domain.Product;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/** In-memory {@link ProductRepository} adapter of the catalog context. */
public final class InMemoryProductRepository implements ProductRepository {

  /** The maximum number of stored products. */
  private static final int MAX_ENTRIES = 10_000;

  private final LinkedHashMap<UUID, Product> products =
      new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<UUID, Product> eldest) {
          return size() > MAX_ENTRIES;
        }
      };

  /** Creates an empty repository. */
  public InMemoryProductRepository() {}

  @Override
  public synchronized Product save(Product product) {
    Objects.requireNonNull(product, "product");
    products.put(product.id(), product);
    return product;
  }

  @Override
  public synchronized Optional<Product> findById(UUID productId) {
    Objects.requireNonNull(productId, "productId");
    return Optional.ofNullable(products.get(productId));
  }

  @Override
  public synchronized Optional<Product> update(
      UUID productId, Function<Product, Optional<Product>> change) {
    return findById(productId).flatMap(change).map(this::save);
  }

  @Override
  public synchronized List<Product> findAll() {
    return List.copyOf(products.values());
  }
}
