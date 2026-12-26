# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Security

- Spring Boot 4.1.4 and Spring Modulith 2.1.3. The 3.5 line has no fix for GHSA-qrf8-rpgm-gx6r.

### Fixed

- A declined payment kept the units reserved for ever. The order is now cancelled and they return to the stock.
- Two simultaneous orders could reserve the same unit.
- An order whose amount overflowed left its units reserved.

### Added

- Orders have a status, `PLACED`, `PAID` or `CANCELLED`, and `Ordering.find`, `confirm` and `cancel`.
- Add the `catalog`, `orders` and `payments` bounded contexts as Spring Modulith application modules with hexagonal `domain`, `application` and `adapters` packages, `OrderPlaced`/`PaymentCompleted`/`PaymentFailed` integration events, an `OutOfStockException` raised through the catalog API, ArchUnit layer rules and `Scenario` tests, documented by the context map in `docs/dominio.md`.
- Initial project structure from the factory utility template.
