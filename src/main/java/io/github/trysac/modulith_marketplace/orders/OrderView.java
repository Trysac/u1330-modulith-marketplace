package io.github.trysac.modulith_marketplace.orders;

import java.time.Instant;
import java.util.UUID;

/**
 * What other modules may know about an order.
 *
 * @param id the order identifier
 * @param productId the ordered product
 * @param quantity the number of units
 * @param amountInCents the total amount in cents
 * @param placedAt the instant the order was placed
 * @param status {@code PLACED}, {@code PAID} or {@code CANCELLED}
 */
public record OrderView(
    UUID id, UUID productId, int quantity, long amountInCents, Instant placedAt, String status) {}
