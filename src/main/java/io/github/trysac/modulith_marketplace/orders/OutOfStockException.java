package io.github.trysac.modulith_marketplace.orders;

import java.util.Objects;
import java.util.UUID;

/**
 * Raised when the catalog cannot satisfy the requested quantity.
 *
 * <p>The failure belongs to the orders context: the module asks the catalog API for stock and
 * translates an insufficient reservation into its own error instead of reaching into the catalog
 * internals. The instance carries a stable machine readable {@link #code() code}, so callers react
 * to the failure without parsing the message.
 */
public final class OutOfStockException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  /** The stable machine readable code of this failure. */
  public static final String CODE = "orders.out-of-stock";

  private final UUID productId;
  private final int requestedQuantity;

  /**
   * Creates the failure.
   *
   * @param productId the product that is out of stock, never {@code null}
   * @param requestedQuantity the requested quantity, must be positive
   */
  public OutOfStockException(UUID productId, int requestedQuantity) {
    super(message(Objects.requireNonNull(productId, "productId"), requestedQuantity));
    if (requestedQuantity < 1) {
      throw new IllegalArgumentException("requestedQuantity must be positive");
    }
    this.productId = productId;
    this.requestedQuantity = requestedQuantity;
  }

  /**
   * Returns the stable machine readable code of the failure.
   *
   * @return {@link #CODE}, never {@code null}
   */
  public String code() {
    return CODE;
  }

  /**
   * Returns the product that is out of stock.
   *
   * @return the product identifier, never {@code null}
   */
  public UUID productId() {
    return productId;
  }

  /**
   * Returns the requested quantity.
   *
   * @return the quantity, always positive
   */
  public int requestedQuantity() {
    return requestedQuantity;
  }

  private static String message(UUID productId, int requestedQuantity) {
    return "product " + productId + " cannot satisfy quantity " + requestedQuantity;
  }
}
