package io.github.trysac.modulith_marketplace.catalog.application;

import io.github.trysac.modulith_marketplace.catalog.Catalog;
import io.github.trysac.modulith_marketplace.catalog.CatalogProduct;
import io.github.trysac.modulith_marketplace.catalog.application.port.ProductRepository;
import io.github.trysac.modulith_marketplace.catalog.domain.Product;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Use cases of the catalog context.
 *
 * <p>The class is framework free: an adapter creates the instance and injects the outbound port.
 */
public final class CatalogService implements Catalog {

  private final ProductRepository products;

  /**
   * Creates the service.
   *
   * @param products the product repository, never {@code null}
   */
  public CatalogService(ProductRepository products) {
    this.products = Objects.requireNonNull(products, "products");
  }

  @Override
  public UUID add(String name, long priceInCents, int stock) {
    UUID productId = UUID.randomUUID();
    products.save(new Product(productId, name, priceInCents, stock));
    return productId;
  }

  @Override
  public Optional<CatalogProduct> find(UUID productId) {
    return products.findById(productId).map(CatalogService::toView);
  }

  @Override
  public List<CatalogProduct> findAll() {
    return products.findAll().stream().map(CatalogService::toView).toList();
  }

  @Override
  public boolean reserve(UUID productId, int quantity) {
    return products.update(productId, product -> product.reserve(quantity)).isPresent();
  }

  @Override
  public void release(UUID productId, int quantity) {
    if (products.update(productId, product -> Optional.of(product.release(quantity))).isEmpty()) {
      throw new IllegalArgumentException("unknown product " + productId);
    }
  }

  private static CatalogProduct toView(Product product) {
    return new CatalogProduct(
        product.id(), product.name(), product.priceInCents(), product.stock());
  }
}
