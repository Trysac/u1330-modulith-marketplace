# Project record

## Objective

Marketplace with several bounded contexts (Catalog, Orders, Payments) in Spring Modulith, each hexagonal, with integration events and a documented context map.

## Scope

- In scope: the three Spring Modulith application modules `catalog`, `orders` and `payments`; each
  module has `domain`, `application` and `adapters` packages and keeps dependencies pointing inward.
- In scope: the public module APIs `Catalog`, `CatalogProduct` and `Ordering`, and the integration
  events `OrderPlaced`, `PaymentCompleted` and `PaymentFailed`.
- In scope: stock reservation through the `catalog` API only, `OutOfStockException` raised by
  `orders`, synchronous in-process event delivery, and in-memory repositories bounded to 10,000
  entries.
- In scope: verification of the module boundaries with Spring Modulith and of the hexagonal layer
  rules with ArchUnit in `MarketplaceArchitectureTest`.
- Out of scope: microservices, real payment providers, a UI and search.

## Timeline

No dated milestones are recorded in the repository.

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 4544545 / 250138 |
| Hours (human) | pending measurement |
| Cost (USD) | 2.0635 |

## Factory run u1330 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-17 | generation | deepseek-v4.1-flash-1017 | yes | 6750 | 122836 | 0 | 0 | 0.1494 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 88454 | 21716 | 0 | 173568 | 0.2645 |
| 2026-12-17 | fix-2 | glm-5.3 | no | 173237 | 21363 | 0 | 823360 | 0.5506 |
| 2026-12-17 | fix-3 | glm-5.3 | no | 110246 | 4556 | 0 | 296704 | 0.2515 |
| 2026-12-17 | fix-4 | glm-5.3 | no | 181258 | 18273 | 0 | 238336 | 0.3961 |
| 2026-12-17 | audit | deepseek-v4.1-flash-1017 | no | 269582 | 39500 | 0 | 1640448 | 0.1381 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 105473 | 7712 | 0 | 414592 | 0.2894 |
| 2026-12-17 | docs | deepseek-v4.1-flash-1017 | no | 22537 | 14182 | 0 | 0 | 0.0238 |

Total: $2.0635. Prices: huawei line, as measured by its adapter. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).

### Run summary

| Field | Value |
|---|---|
| Configuration | config-3 |
| Generation model | deepseek-v4.1-flash-1017 |
| Generation effort | high |
| Fix rounds | 1 |
| Elapsed (queue to ready) | 906.6 min |

| Round | Gate results |
|---|---|
| 0 | format ok, lint failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 1 | format ok, lint ok, semgrep ok, tests failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 2 | format ok, lint ok, semgrep ok, tests failed |
| 3 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit failed |
| 4 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit failed |
| 5 | run by hand on 2026-12-26, on Linux: every gate ok |
