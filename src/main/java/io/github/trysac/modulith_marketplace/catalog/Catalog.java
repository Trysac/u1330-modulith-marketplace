package io.github.trysac.modulith_marketplace.catalog;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public API of the {@code catalog} bounded context.
 *
 * <p>Other modules read products and reserve stock only through this interface; the domain model,
 * the application services and the adapters of the module stay internal.
 */
public interface Catalog {

  /**
   * Registers a new product.
   *
   * @param name the display name, never blank
   * @param priceInCents the unit price in cents, never negative
   * @param stock the initial stock, never negative
   * @return the identifier of the new product
   */
  UUID add(String name, long priceInCents, int stock);

  /**
   * Looks a product up.
   *
   * @param productId the product identifier, never {@code null}
   * @return the product when it exists
   */
  Optional<CatalogProduct> find(UUID productId);

  /**
   * Lists every product.
   *
   * @return the products, never {@code null}
   */
  List<CatalogProduct> findAll();

  /**
   * Reserves stock for a future purchase.
   *
   * @param productId the product identifier, never {@code null}
   * @param quantity the requested quantity, must be positive
   * @return {@code true} when the stock was reserved, {@code false} when it was insufficient
   */
  boolean reserve(UUID productId, int quantity);

  /**
   * Returns reserved units to the stock, once per cancelled reservation.
   *
   * @param productId the product identifier, never {@code null}
   * @param quantity the reserved quantity, must be positive
   * @throws IllegalArgumentException when the product does not exist
   */
  void release(UUID productId, int quantity);
}
