package io.github.trysac.modulith_marketplace.payments.adapters;

import io.github.trysac.modulith_marketplace.payments.application.port.PaymentRepository;
import io.github.trysac.modulith_marketplace.payments.domain.Payment;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** In-memory {@link PaymentRepository} adapter of the payments context. */
public final class InMemoryPaymentRepository implements PaymentRepository {

  /** The maximum number of stored payments. */
  private static final int MAX_ENTRIES = 10_000;

  private final LinkedHashMap<UUID, Payment> payments =
      new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<UUID, Payment> eldest) {
          return size() > MAX_ENTRIES;
        }
      };

  /** Creates an empty repository. */
  public InMemoryPaymentRepository() {}

  @Override
  public synchronized Payment save(Payment payment) {
    Objects.requireNonNull(payment, "payment");
    payments.put(payment.orderId(), payment);
    return payment;
  }

  @Override
  public synchronized Optional<Payment> findByOrderId(UUID orderId) {
    Objects.requireNonNull(orderId, "orderId");
    return Optional.ofNullable(payments.get(orderId));
  }

  @Override
  public synchronized List<Payment> findAll() {
    return List.copyOf(payments.values());
  }
}
