# Experiment 13: Persistence context, flush vs commit

**Code:** `com.txlab.exp13_persistence_context.PersistenceContextService` · **Test:** `Exp13PersistenceContextTest`
· **Run:** `./mvnw test -Dtest=Exp13*`

## Scenario
Inside one transaction the balance (start 100, deposit 50) is read three ways: from the entity; with
`JdbcTemplate` (same connection as the JPA transaction); with a raw connection straight from the pool (another
connection).

## Predict
1. `flushIsNotCommit`: entity value; SQL value before `flush()`; after `flush()`; on the other connection; in the DB after return.
2. `autoFlushBeforeQuery`: SQL value before and after `accounts.findAll()`.
3. `findById` twice in one transaction: same object?
4. Row updated with SQL behind Hibernate's back: what does a second `findById` return? After `refresh()`?
5. Change an entity after the transaction returned it.

<details><summary><b>Answers (verified)</b></summary>

1. 150 · **100** · 150 · **100** · 150.
2. 100 → **150**. The JPQL query triggered an automatic flush.
3. Yes (first-level cache: one object per row per persistence context).
4. **100** (cached; Hibernate doesn't re-read), then 999 after `refresh()`.
5. Nothing is saved: the entity is detached.
</details>
