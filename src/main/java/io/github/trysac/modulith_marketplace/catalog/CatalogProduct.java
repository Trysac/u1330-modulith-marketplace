package io.github.trysac.modulith_marketplace.catalog;

import java.util.Objects;
import java.util.UUID;

/**
 * An immutable view of a product as published by the {@code catalog} module.
 *
 * @param id the product identifier
 * @param name the display name
 * @param priceInCents the unit price in cents, never negative
 * @param stock the number of units available, never negative
 */
public record CatalogProduct(UUID id, String name, long priceInCents, int stock) {

  /** The maximum length of a product name. */
  public static final int MAX_NAME_LENGTH = 120;

  /** Validates the values. */
  public CatalogProduct {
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
}
