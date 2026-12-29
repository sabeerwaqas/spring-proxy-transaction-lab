# Experiment 18: Isolation and concurrent updates

**Code:** `com.txlab.exp18_isolation.ConcurrencyLab` · **Test:** `Exp18IsolationTest` · **Run:** `./mvnw test -Dtest=Exp18*`

Transaction A runs on the calling thread; transaction B runs on a second thread at a chosen moment inside A, so
the interleaving is deterministic. `TransactionTemplate` makes the boundaries visible.

## Predict
1. MariaDB's default isolation level?
2. A reads balance (100); B adds 50 and commits; A reads again. Under REPEATABLE READ? Under READ COMMITTED?
3. Lost update: A loads the account; B loads it, deposits 10, commits; A deposits 10, commits. Final balance?
4. Same with `findForUpdate` (`SELECT … FOR UPDATE`): is B blocked while A holds the row? Final balance?
5. Inventory with `@Version`, stock 10: A loads; B reserves 1 and commits; A reserves 1. Result?

<details><summary><b>Answers (verified, MariaDB 11.4 InnoDB)</b></summary>

1. `REPEATABLE-READ`.
2. REPEATABLE READ: 100 and **100** (one snapshot for the whole transaction). READ COMMITTED: 100 and **150**.
3. **110**: one deposit lost, no error.
4. B blocked: yes. Final **120**.
5. `ObjectOptimisticLockingFailureException` for A; stock **9** (only B's reservation).
</details>

## Choosing
Pessimistic locks: high contention, short transactions. Optimistic `@Version`: low contention; the caller must
retry or report a conflict. Isolation level alone doesn't prevent lost updates in read-modify-write code.
