# Testing

## Running

```sh
mvn test
```

The suite uses JUnit 5, Spring Modulith test and ArchUnit. It runs against the in-memory adapters and
does not need a network, Docker, a database or an external service.

## Policy

- Tests assert observable effects: returned values, stored state, published events and thrown
  exceptions.
- Domain and application tests construct records, services and repositories directly; hand-written
  fakes implement the outbound ports where a test needs one.
- `OrdersModuleTest` uses a fixed `Clock` so timestamps are deterministic.
- Architecture rules are executable tests in `MarketplaceArchitectureTest`; they run in the same
  `mvn test` suite as the module tests.
- No property-based tests, coverage threshold, conformance tag or external-service test is present in
  the repository.

## Tiers

- Unit-style tests: `CatalogModuleTest` covers `Product` and `CatalogProduct` invariants, immutable
  stock reservation, `CatalogService` add/find/reserve and `InMemoryProductRepository`.
  `OrdersModuleTest` covers `Order` and `OrderPlaced` invariants, `OutOfStockException`, order
  placement and event publication, rejection of unknown products and invalid quantities, and
  `InMemoryOrderRepository`.
- Scenario tests: `OrderPlacedScenarioTest` starts the `orders` module with `catalog` and asserts that
  placing an order publishes `OrderPlaced` with the expected order id, product id, quantity and
  amount; it also asserts that a product with stock 0 raises `OutOfStockException`.
  `PaymentScenarioTest` starts the `payments` module with `catalog` and `orders` and uses `Scenario`
  for an affordable order that is paid and an expensive order that is declined.
- Architecture tests: `MarketplaceArchitectureTest` asserts exactly three application modules,
  the presence of the `domain`, `application` and `adapters` packages in each module, freedom of
  `domain` from frameworks and outer layers, freedom of `application` from adapters and frameworks,
  and that outbound ports are interfaces.

## Layout

Tests live in `src/test/java/io/github/trysac/modulith_marketplace`:

- `MarketplaceArchitectureTest.java` — Spring Modulith and ArchUnit rules.
- `NoopTransactionManager.java` — no-op transaction manager used by the `Scenario` tests.
- `catalog/CatalogModuleTest.java` — catalog domain, service and in-memory adapter.
- `orders/OrdersModuleTest.java` — orders domain, service, events and in-memory adapter.
- `orders/OrderPlacedScenarioTest.java` — Spring Modulith scenario for `OrderPlaced`.
- `payments/PaymentScenarioTest.java` — Spring Modulith scenarios for `PaymentCompleted` and
  `PaymentFailed`.

There are no test fixtures or golden files in the provided test tree.
