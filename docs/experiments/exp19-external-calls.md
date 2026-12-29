# Experiment 19: External API calls and the outbox

**Code:** `com.txlab.exp19_external_calls` · **Test:** `Exp19ExternalCallsTest` · **Run:** `./mvnw test -Dtest=Exp19*`

`ExternalPaymentClient` stands in for a payment provider; its `charges()` list is "the outside world".
Checkout = save order, charge card, reserve stock (stock is 1, so ordering 5 fails after the charge).

## Predict
1. `checkoutCallingProviderInsideTransaction("SKU-1", 5)`: orders in DB? charges?
2. Are DB connections busy during the external call?
3. `checkoutChargingAfterCommit`: charges when it fails? when it succeeds?
4. `checkoutWithOutbox`: outbox rows and charges on failure? On success, before and after `relayPending()`? Second relay?

<details><summary><b>Answers (verified)</b></summary>

1. Orders **0**, charges **1**: the customer paid for an order that doesn't exist.
2. Yes, at least 1 active pooled connection for the whole duration of the call.
3. Failure: 0 charges. Success: 1. `afterCommit()` runs only after a successful commit.
4. Failure: 0 rows, relay sends nothing. Success: 0 charges until the relay runs, then 1; the second relay sends 0.
</details>

## Trade-offs
- **After-commit callback:** simple. But if the process dies between commit and call, the call never
  happens, and a failure of the call can't roll back the order.
- **Outbox:** the intent is committed atomically with the data; a relay retries until it succeeds. Delivery is
  at-least-once, so the receiver must be idempotent (use the order id as idempotency key).
- **Never:** hold a DB transaction open across a network call.

Compare with the WowBuddies backend: `CallService.join` calls a provider inside its transaction. That's harmless
while the provider is a mock, and worth revisiting when it becomes real.
