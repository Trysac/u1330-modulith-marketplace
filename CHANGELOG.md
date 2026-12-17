# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Add the `catalog`, `orders` and `payments` bounded contexts as Spring Modulith application modules with hexagonal `domain`, `application` and `adapters` packages, `OrderPlaced`/`PaymentCompleted`/`PaymentFailed` integration events, an `OutOfStockException` raised through the catalog API, ArchUnit layer rules and `Scenario` tests, documented by the context map in `docs/dominio.md`.
- Initial project structure from the factory utility template.
