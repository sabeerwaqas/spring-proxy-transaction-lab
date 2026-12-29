# Experiment 10: REQUIRES_NEW (audit log)

**Code:** `com.txlab.exp10_requires_new` · **Test:** `Exp10RequiresNewTest` · **Run:** `./mvnw test -Dtest=Exp10*`

## Scenario
`OrderPlacementService.placeOrder` (`@Transactional`) saves an order and calls `AuditService.record`
(`REQUIRES_NEW`). `placeOrderThenFail` does the same and then throws. `orderCountsFromBothTransactions` saves an
order and counts orders in its own transaction and in a REQUIRES_NEW one.

## Predict
1. Transaction names before / inside / after the audit call.
2. After `placeOrderThenFail`: rows in `purchase_order`? in `audit_log`?
3. The two counts.

## Inspect
`Suspending current transaction, creating new transaction with name [...AuditService.record]`, then a commit,
then `Resuming suspended transaction after completion of inner transaction`.

<details><summary><b>Answers (verified)</b></summary>

1. `placeOrder` → `AuditService.record` → `placeOrder` (suspended, then resumed).
2. Orders **0**, audit **1**. The audit committed before the outer method threw.
3. **1** and **0**. The new transaction runs on a different connection and can't see uncommitted rows.
</details>

## Watch out
Each REQUIRES_NEW holds a second connection while the first one waits: N concurrent requests need 2N
connections. And if the inner transaction needs a row lock the outer one holds, it waits on itself (lock-wait
timeout). *The lock case is not demonstrated here.*
