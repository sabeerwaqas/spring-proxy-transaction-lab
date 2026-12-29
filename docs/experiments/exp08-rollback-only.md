# Experiment 08: Swallowed exceptions and rollback-only

**Code:** `com.txlab.exp08_rollback_only` · **Test:** `Exp08RollbackOnlyTest` · **Run:** `./mvnw test -Dtest=Exp08*`

## Scenario
Every `RollbackOnlyService` method is `@Transactional`, saves an account, then:
1. throws and catches its own exception;
2. calls `RiskyStep.failInsideCallersTransaction()` (`@Transactional`, REQUIRED) and catches the exception;
3. calls `RiskyStep.failWithoutTransactionalAnnotation()` and catches;
4. calls `RiskyStep.saveThenFailInOwnTransaction()` (REQUIRES_NEW) and catches;
5. calls `setRollbackOnly()` and returns normally;
6. saves the same payment reference twice (UNIQUE) and catches `DataIntegrityViolationException`.

## Predict
Outcome for each: commit, silent rollback, or exception? Which?

## Inspect
For case 2 the log shows `Participating transaction failed - marking existing transaction as rollback-only`
and `Setting JPA transaction on EntityManager [...] rollback-only`, written when `RiskyStep`'s interceptor sees
the exception, long before the outer method tries to commit.

<details><summary><b>Answers (verified)</b></summary>

| Case | Result |
|---|---|
| 1 own catch | commit |
| 2 joined tx bean | **`UnexpectedRollbackException`** (message mentions "rollback-only"), nothing saved |
| 3 plain bean | commit |
| 4 REQUIRES_NEW bean | outer committed, inner rolled back |
| 5 `setRollbackOnly()` | **silent** rollback, no exception |
| 6 duplicate key | **`UnexpectedRollbackException`**, nothing saved: the repository's `save` was a participant |

The deciding question: did the failing call cross a **transactional proxy that joined** my transaction?
</details>

## Fixes for case 2/6
Don't catch it (let the whole unit fail); or run the optional step in `REQUIRES_NEW`; or check the condition
before acting (e.g. `existsByReference`) instead of relying on an exception.
