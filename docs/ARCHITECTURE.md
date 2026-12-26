# Architecture

## Purpose

`io.github.trysac:modulith-marketplace` is a marketplace built as a modular monolith: three bounded
contexts (catalog, orders, payments) in one Spring Boot application, each hexagonal, with
integration events and a documented context map. Spring Modulith verifies the module boundaries.

## Shape

```text
io.github.trysac.modulith_marketplace (base package: bootstrap only)
  +-- catalog   (Spring Modulith module)
  |     +-- domain      pure Java 21 records, no framework imports
  |     +-- application use cases + outbound ports (interfaces)
  |     +-- adapters    Spring configuration, in-memory repository
  +-- orders    (module: same layout; publishes OrderPlaced)
  +-- payments (module: same layout; consumes OrderPlaced, publishes PaymentCompleted/PaymentFailed)
```

- **Public API**: each module's base package (`Catalog`, `CatalogProduct`, `Ordering`,
  `OrderPlaced`, `OrderView`, `PaymentEvent`, `PaymentCompleted`, `PaymentFailed`). Cross-module calls and events
  only touch these types.
- **Layers**: dependencies point inward — `domain` imports nothing outside the JDK, `application`
  imports only `domain`, `adapters` may import `application` and `domain`. The domain packages are
  free of Spring and every outbound port is an interface implemented by an adapter.
- **Events**: `Ordering.place` publishes `OrderPlaced` through the `EventPublisher` port; the
  payments context consumes it with a plain `@EventListener` and publishes `PaymentCompleted` or
  `PaymentFailed`, and then confirms or cancels the order. Delivery is synchronous, in-process, at publish time; there is no transaction
  boundary because the stores are in memory.
- **Persistence**: in-memory repositories with a bounded number of entries, so the application runs
  and is tested offline.

## Quality contract

`scripts/Check.java` is the single definition of the gates; `fabrica.json` tells the factory and CI
how to run it. The ArchUnit suite in `MarketplaceArchitectureTest` enforces the layer rules per
context and `ApplicationModules.of(MarketplaceApplication.class).verify()` enforces the module
boundaries. See [TESTING.md](TESTING.md).

## Decisions

Architecture decisions are recorded in [decisions/](decisions/) as numbered ADRs.
