# Domain model of the marketplace

The marketplace is one deployable unit split into **3 bounded contexts**. Each context is a
Spring Modulith application module with its own hexagonal layers, its own model and its own tests.

## Ubiquitous language

| Term | Meaning |
|---|---|
| Product | A sellable unit of the catalog with a name, a unit price in cents and a stock. |
| Stock | The number of units of a product that can still be reserved. |
| Reservation | The act of taking units out of the stock of a product; it is refused when the stock is insufficient. |
| Order | A request to buy a quantity of one product, priced at the moment it was placed. |
| Payment | The attempt to settle the amount of exactly one order. |
| Authorisation | The decision of the payment gateway: approved or declined. |
| Integration event | An immutable record a context publishes so that other contexts can react without being called. |

## Aggregates and their invariants

Every aggregate is an immutable record that validates itself in its compact constructor and
protects its invariants in its own methods. Value objects (`CatalogProduct`, `OrderPlaced`,
`PaymentCompleted`, `PaymentFailed`, `PaymentAuthorization`) validate the same way; the domain
packages import nothing outside the JDK.

### `catalog` — `Product`

Fields: `id`, `name`, `priceInCents`, `stock`.

* The identifier and the name are mandatory and the name is neither blank nor longer than
  `Product.MAX_NAME_LENGTH` characters.
* The price is never negative; the stock is never negative.
* `reserve(quantity)` refuses a non-positive quantity, returns an empty value when the stock is
  lower than the quantity and otherwise returns a **new** product with the reduced stock, leaving
  the receiver untouched.
* `release(quantity)` returns the units of a cancelled order.
* A reservation reads and writes the product in one step (`ProductRepository.update`), so two
  simultaneous orders cannot take the same unit.

### `orders` — `Order`

Fields: `id`, `productId`, `quantity`, `amountInCents`, `placedAt`, `status`.

* The identifier, the product and the placement instant are mandatory.
* The quantity is at least one and the amount is never negative.
* `Order.place(...)` is the only way to create a placed order; the application service of the
  context raises the `OrderPlaced` integration event.
* The context refuses an order whose quantity the catalog cannot reserve and translates that into
  its own `OutOfStockException`, using only the `Catalog` API of the catalog context.
* An order starts `PLACED` and ends `PAID` or `CANCELLED`; the two ends exclude each other and
  repeating one has no effect. A cancelled order returns its units to the catalog exactly once.

### `payments` — `Payment`

Fields: `orderId`, `amountInCents`.

* A payment belongs to exactly one order; the identifier is mandatory and the amount is never
  negative.
* The application service settles the payment and raises `PaymentCompleted` (approved) or
  `PaymentFailed` (declined). The reason is neither blank nor longer than
  `PaymentFailed.MAX_REASON_LENGTH` characters.
* `PaymentAuthorization` is a sealed interface: a gateway either approves or declines, and no
  third outcome exists.

## Context map

The map below shows the **3** contexts and their relationships.

```mermaid
flowchart LR
  Orders[orders] -->|customer / supplier, calls the Catalog API| Catalog[catalog]
  Payments[payments] -->|consumes OrderPlaced, then confirms or cancels| Orders
  Payments -->|publishes PaymentCompleted / PaymentFailed| Sink((downstream consumers))
```

| Upstream | Downstream | Relationship | Contract |
|---|---|---|---|
| `catalog` | `orders` | Customer / supplier | `Catalog`, `CatalogProduct` — the only types `orders` may import. |
| `orders` | `payments` | Published language and API | The `OrderPlaced` record, and `Ordering.confirm` / `Ordering.cancel` once the payment is settled. |
| `payments` | external consumers | Published language | `PaymentCompleted` and `PaymentFailed`, both `PaymentEvent`s. |

Rules the map enforces:

* `orders` depends on `catalog`, `payments` depends on `orders`; there is no cycle
  (`orders` never listens to the payment events: `payments` calls its API), which is why
  `ApplicationModules.of(MarketplaceApplication.class).verify()` passes.
* `catalog` and `payments` never depend on each other.
* No context reads the `domain`, `application` or `adapters` package of another context: only the
  types of the module base package form the published API.
* The ArchUnit suite in `MarketplaceArchitectureTest` checks the same rules per context: the
  `domain` packages are framework free, dependencies point inward, the outbound ports are
  interfaces and no domain or application class references an adapter.

## Sequence of a purchase

1. A client calls `Ordering.place(productId, quantity)` in the orders context.
2. The orders context asks the catalog context for the product and reserves the stock through
   `Catalog`. An insufficient stock raises `OutOfStockException`; nothing is published.
3. The order is stored and `OrderPlaced` is published synchronously through Spring's application
   events (a plain `@EventListener` consumes it), so it is delivered in-process at publish time;
   there is no transaction boundary because the stores are in memory.
4. The payments context consumes `OrderPlaced`, stores the payment attempt and asks the gateway
   for an authorisation.
5. The payments context publishes `PaymentCompleted` or `PaymentFailed`.
6. `PaymentSettledListener` confirms the order, or cancels it and the units go back to the stock.

If the gateway throws, the order stays `PLACED` with its units reserved and the caller of `place`
gets the exception. Nothing retries it: a real gateway needs a durable outbox.
