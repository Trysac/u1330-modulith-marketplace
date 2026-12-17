# Security notes

## Threat model

`io.github.trysac:modulith-marketplace` is a Spring Boot application with in-memory persistence. The
declared dependencies do not include a web starter, so the application does not expose HTTP
endpoints.

Defended:

- Invalid domain values are rejected by the record constructors: product names must be non-blank and
  at most 120 characters, payment failure reasons non-blank and at most 200 characters, prices,
  stock, amounts and quantities have the documented positive or non-negative bounds.
- `Ordering.place` rejects a null product id, a quantity below 1 and an unknown product; insufficient
  stock is reported as `OutOfStockException` with the stable code `orders.out-of-stock`.
- Module boundaries are executable rules: Spring Modulith verifies exactly `catalog`, `orders` and
  `payments`, and ArchUnit checks that `domain` is free of Spring, Jakarta and SLF4J, that it depends
  only on the JDK and its own module, that `application` does not depend on `adapters` or frameworks,
  and that outbound ports are interfaces.
- The payment gateway is deterministic and simulated; it authorises amounts up to 100,000 cents and
  declines larger amounts.
- Persistence is in memory and bounded: each repository keeps at most 10,000 entries and evicts the
  eldest entry. There is no database, SQL, file upload or untrusted deserialization path in the
  application code.
- Event delivery is synchronous and in-process through Spring's `ApplicationEventPublisher`; no
  network client is used.

Not defended:

- There is no authentication, authorization, tenant isolation or rate limiting.
- There is no durable storage, audit log or replay protection; restarting the process loses all state,
  and events have no idempotency or deduplication key.
- There is no transaction boundary in the application configuration. Listener exceptions propagate to
  the caller, and a failure after a stock reservation or payment save does not roll back the
  in-memory store.
- The simulated gateway trusts the amount supplied by the caller. Amounts above 100,000 cents are
  declined, but no real provider, card data, 3-D Secure or fraud check exists.
- Integer arithmetic in `Ordering.place` uses `Math.multiplyExact`; an overflowing price multiplied by
  quantity raises `ArithmeticException` instead of being charged.
- Secrets, signing keys and Maven Central credentials are out of scope for the repository and are
  never stored in it.

## Publishing

Releases are git tags; publishing to Maven Central needs a namespace account and a signing key,
which are never stored in the repository. To report a vulnerability, use the repository's security
policy.
