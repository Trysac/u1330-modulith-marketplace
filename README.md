# modulith-marketplace

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![CI](https://github.com/Trysac/u1330-modulith-marketplace/actions/workflows/ci.yml/badge.svg)](https://github.com/Trysac/u1330-modulith-marketplace/actions/workflows/ci.yml)

Marketplace with several bounded contexts (Catalog, Orders, Payments) in Spring Modulith, each hexagonal, with integration events and a documented context map

## Problem

A modular monolith drifts into a big ball of mud: without verifiable boundaries, every context
starts reaching into every other context's internals. This marketplace keeps each bounded context
(catalog, orders, payments) hexagonal and lets Spring Modulith verify the module boundaries.

## Install

Maven coordinates `io.github.trysac:modulith-marketplace`. Until it is published to Maven Central, build
it from a checkout with `mvn install`, then declare the dependency with the version in `pom.xml`:

```xml
<dependency>
  <groupId>io.github.trysac</groupId>
  <artifactId>modulith-marketplace</artifactId>
  <version>0.1.0</version>
</dependency>
```

Requires Java 21 or newer. The application uses Spring Boot 4.1.4 and Spring Modulith 2.1.3; the
tests use JUnit 6, Spring Modulith test and ArchUnit 1.5.1. There is no jqwik test suite in the
repository.

## Usage

```java
var context = org.springframework.boot.SpringApplication.run(
    io.github.trysac.modulith_marketplace.MarketplaceApplication.class);
var catalog = context.getBean(io.github.trysac.modulith_marketplace.catalog.Catalog.class);
var ordering = context.getBean(io.github.trysac.modulith_marketplace.orders.Ordering.class);
var productId = catalog.add("Mechanical keyboard", 12_500L, 5);
var orderId = ordering.place(productId, 2);
System.out.println(ordering.find(orderId).orElseThrow().status()); // PAID
context.close();
```

`Ordering.place` publishes `OrderPlaced`; the payments context consumes it synchronously and
publishes `PaymentCompleted` or `PaymentFailed`. The order ends `PAID`, or `CANCELLED` with its units
back in the stock.

## Public API

- `io.github.trysac.modulith_marketplace.catalog.Catalog`: `UUID add(String name, long priceInCents, int stock)`, `Optional<CatalogProduct> find(UUID productId)`, `List<CatalogProduct> findAll()`, `boolean reserve(UUID productId, int quantity)`, `void release(UUID productId, int quantity)`.
- `io.github.trysac.modulith_marketplace.catalog.CatalogProduct`: immutable record `(UUID id, String name, long priceInCents, int stock)`. `name` is non-blank and at most 120 characters; `priceInCents` and `stock` are non-negative.
- `io.github.trysac.modulith_marketplace.orders.Ordering`: `UUID place(UUID productId, int quantity)`, `Optional<OrderView> find(UUID orderId)`, `void confirm(UUID orderId)`, `void cancel(UUID orderId)`. A null product or quantity below 1 is rejected; an unknown product raises `IllegalArgumentException`; insufficient stock raises `OutOfStockException`.
- `io.github.trysac.modulith_marketplace.orders.OrderView`: immutable record `(UUID id, UUID productId, int quantity, long amountInCents, Instant placedAt, String status)`; the status is `PLACED`, `PAID` or `CANCELLED`.
- `io.github.trysac.modulith_marketplace.orders.OrderPlaced`: immutable record `(UUID orderId, UUID productId, int quantity, long amountInCents, Instant placedAt)`.
- `io.github.trysac.modulith_marketplace.orders.OutOfStockException`: carries `CODE = "orders.out-of-stock"`, the product id and the requested quantity.
- `io.github.trysac.modulith_marketplace.payments.PaymentEvent`: sealed interface implemented by `PaymentCompleted(UUID orderId, long amountInCents, Instant settledAt)` and `PaymentFailed(UUID orderId, long amountInCents, String reason, Instant settledAt)`. A failure reason is non-blank and at most 200 characters.

Errors are explicit: null required values raise `NullPointerException`; invalid names, negative
amounts or stock, and unknown products passed to `Ordering.place` raise `IllegalArgumentException`;
`Catalog.reserve` returns `false` for an unknown product or insufficient stock, and for an existing
product a quantity below 1 raises `IllegalArgumentException`; `Ordering.place` raises
`OutOfStockException` when the catalog cannot reserve the requested quantity; multiplying price by
quantity uses `Math.multiplyExact` and can raise `ArithmeticException`.

Limits and options: product names are limited to 120 characters and payment failure reasons to 200.
Each in-memory repository keeps at most 10,000 entries and evicts the eldest entry. The simulated
payment gateway authorises amounts up to 100,000 cents and declines larger amounts. No configuration
properties are defined; the adapters are wired in `CatalogConfiguration`, `OrdersConfiguration` and
`PaymentsConfiguration`.

## Documentation

- [Architecture](docs/ARCHITECTURE.md) and [decisions](docs/decisions/)
- [Testing](docs/TESTING.md) and [security](docs/SECURITY.md)
- [Project record](docs/PROJECT.md) and [stack](docs/STACK.md)
- [Changelog](CHANGELOG.md) and [contributing guide](CONTRIBUTING.md)

## How to verify

Run `mvn test` from the repository root. It executes the JUnit 6, Spring Modulith and ArchUnit tests
described in [TESTING.md](docs/TESTING.md); no external service or network access is required.

## License

[MIT](LICENSE).
