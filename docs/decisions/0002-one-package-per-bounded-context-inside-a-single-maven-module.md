# One package per bounded context inside a single Maven module

Status: accepted (generated, pending human review)

## Context

The build is fixed to a single Maven artifact, yet the marketplace needs three independently evolvable bounded contexts (catalog, orders, payments) whose boundaries are verifiable rather than conventional. A microservice split is out of scope, and a flat layered package layout (one package per technical layer) would let any context reach into any other.

## Decision

The base package io.github.trysac.modulith_marketplace holds only the bootstrap (the Spring Boot application class). Its three direct sub-packages catalog, orders and payments are Spring Modulith application modules, so ApplicationModules.of(MarketplaceApplication.class) detects exactly three. Each module repeats the same hexagonal layout: domain (pure Java 21 records that validate their invariants and import nothing outside the JDK), application (framework-free use cases plus outbound ports declared as interfaces) and adapters (Spring configuration, in-memory repositories, the simulated gateway and the @EventListener inbound adapter). Cross-module calls only touch the module base package, which is the published API: orders calls Catalog and reads CatalogProduct, payments listens to the OrderPlaced record published by orders. Integration events are immutable records in the producer's base package and are raised by the application service; event publication lives in the adapters behind the EventPublisher port, so the domain and the application stay free of Spring. Events are delivered synchronously, in-process, at publish time; there is no transaction boundary because the stores are in memory.

## Consequences

Module boundaries are executable: ApplicationModules.verify() fails the build on a cycle or on a reach into another module's internals, and the ArchUnit suite in MarketplaceArchitectureTest enforces the per-context hexagonal rules that Modulith does not express (domain free of frameworks, inward dependencies, outbound ports as interfaces, adapters never referenced by domain or application). There is no separate bootstrap package: a fourth top-level package would be detected as a fourth module and break the required three, so the bootstrap lives in the base package itself. The base package holds no shared types: each
context owns its own error and port types, so nothing couples the three contexts beyond the
published APIs and events. Persistence is in memory with a bounded number of entries, so the application runs and is tested offline; swapping in a real store means adding an adapter and a transaction manager and touches neither the domain nor the application layer.
