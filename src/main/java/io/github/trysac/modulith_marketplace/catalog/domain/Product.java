package io.github.trysac.modulith_marketplace.catalog.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * The product aggregate of the catalog context.
 *
 * <p>Instances are immutable: {@link #reserve(int)} returns a new product and leaves the receiver
 * untouched. The compact constructor enforces every invariant of the aggregate.
 *
 * @param id the product identifier
 * @param name the display name
 * @param priceInCents the unit price in cents, never negative
 * @param stock the number of units available, never negative
 */
public record Product(UUID id, String name, long priceInCents, int stock) {

  /** The maximum length of a product name. */
  public static final int MAX_NAME_LENGTH = 120;

  /**
   * Validates the values.
   *
   * @throws IllegalArgumentException when a value violates an invariant
   */
  public Product {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(name, "name");
    if (name.isBlank()) {
      throw new IllegalArgumentException("name must not be blank");
    }
    if (name.length() > MAX_NAME_LENGTH) {
      throw new IllegalArgumentException("name must not exceed " + MAX_NAME_LENGTH + " characters");
    }
    if (priceInCents < 0) {
      throw new IllegalArgumentException("priceInCents must not be negative");
    }
    if (stock < 0) {
      throw new IllegalArgumentException("stock must not be negative");
    }
  }

  /**
   * Reserves stock.
   *
   * @param quantity the requested quantity, must be positive
   * @return the product with the reduced stock, or an empty value when the stock is insufficient
   * @throws IllegalArgumentException when the quantity is not positive
   */
  public Optional<Product> reserve(int quantity) {
    if (quantity < 1) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    if (quantity > stock) {
      return Optional.empty();
    }
    return Optional.of(new Product(id, name, priceInCents, stock - quantity));
  }

  /**
   * Returns reserved units to the stock.
   *
   * @param quantity the returned quantity, must be positive
   * @return the product with the increased stock
   * @throws IllegalArgumentException when the quantity is not positive
   * @throws ArithmeticException when the stock would overflow
   */
  public Product release(int quantity) {
    if (quantity < 1) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    return new Product(id, name, priceInCents, Math.addExact(stock, quantity));
  }
}
