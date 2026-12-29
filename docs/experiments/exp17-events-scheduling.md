# Experiment 17: Event listeners and scheduled jobs

**Code:** `com.txlab.exp17_events_scheduling` · **Tests:** `Exp17EventsTest`, `Exp17SchedulingTest`
· **Run:** `./mvnw test -Dtest='Exp17*'`

## Scenario
`AccountOpeningWithEvents.open` (`@Transactional`) saves an account and publishes `AccountOpenedEvent`.
Listeners in `AccountEventListeners`:
- `@EventListener immediately`: throws for owners starting with `reject`;
- `@TransactionalEventListener(AFTER_COMMIT) afterCommitPlainWrite`: saves an audit row, no annotation;
- `@TransactionalEventListener(AFTER_COMMIT) @Transactional(REQUIRES_NEW) afterCommitNewTransaction`: saves an audit row;
- `@TransactionalEventListener(AFTER_ROLLBACK) afterRollback`.

`InterestJob` (enabled only with `lab.scheduling.enabled=true`) has a `@Scheduled @Transactional` job and a
`@Scheduled` job calling its own `@Transactional` method.

## Predict
1. Successful `open`: listener order? Is `immediately` inside the transaction? Which audit rows exist?
2. `open(..., fail = true)`: which listeners run?
3. `open("reject-me")`: is the account saved?
4. Event published with no transaction: which listeners run?
5. The two scheduled jobs: transaction or not? thread?

<details><summary><b>Answers (verified)</b></summary>

1. `immediately active=true` → `afterCommit-plain` → `afterCommit-requiresNew`. Only
   **`after-commit requires-new: alice`** is saved: the plain write in AFTER_COMMIT is silently lost.
2. `immediately`, then `afterRollback`. No AFTER_COMMIT listener runs, no audit rows.
3. No: the synchronous listener's exception rolled back the publisher's transaction.
4. Only `immediately active=false`. Transactional listeners are skipped without a transaction
   (`fallbackExecution = false` by default).
5. `@Scheduled @Transactional` → active, thread `scheduling-1`. Self-invoked → not active.
</details>

## Rule of thumb
Any listener that writes in AFTER_COMMIT needs `@Transactional(propagation = REQUIRES_NEW)` (Spring's documentation says that
since 6.1, `@Transactional` on a `@TransactionalEventListener` must be REQUIRES_NEW or NOT_SUPPORTED; not tested here). Plain `@EventListener` shares the publisher's
transaction and fate.
