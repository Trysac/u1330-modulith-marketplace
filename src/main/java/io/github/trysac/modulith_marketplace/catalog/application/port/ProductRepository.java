package io.github.trysac.modulith_marketplace.catalog.application.port;

import io.github.trysac.modulith_marketplace.catalog.domain.Product;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/** Outbound port of the catalog context used to persist products. */
public interface ProductRepository {

  /**
   * Stores a product, replacing any previous state.
   *
   * @param product the product to store, never {@code null}
   * @return the stored product
   */
  Product save(Product product);

  /**
   * Looks a product up.
   *
   * @param productId the product identifier, never {@code null}
   * @return the product when it exists
   */
  Optional<Product> findById(UUID productId);

  /**
   * Changes one product. Two calls for the same product never see the same previous state.
   *
   * @param productId the product identifier, never {@code null}
   * @param change gives the new state, or an empty value to leave the product as it is
   * @return the new state, or an empty value when nothing changed or the product does not exist
   */
  Optional<Product> update(UUID productId, Function<Product, Optional<Product>> change);

  /**
   * Lists every stored product.
   *
   * @return the products in insertion order
   */
  List<Product> findAll();
}
