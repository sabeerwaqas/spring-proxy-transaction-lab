# Experiment 07: Rollback rules

**Code:** `com.txlab.exp07_rollback_rules` · **Test:** `Exp07RollbackRulesTest` · **Run:** `./mvnw test -Dtest=Exp07*`

## Scenario
Each `RollbackRulesService` method saves an account and then throws: `IllegalStateException`;
`PaymentDeclinedException` (checked); the same with `rollbackFor`; `FraudSuspectedException` (unchecked) with
`noRollbackFor`; `AssertionError`. `AfterCommitFailureService.openThenFail` calls a transactional `open()` and
throws after it returns.

## Predict
For each of the six: does the account exist afterwards? Does the caller get the exception?

## Inspect
Search the log for `Completing transaction for [...] after exception` followed by either `Rolling back` or
`Committing`.

<details><summary><b>Answers (verified)</b></summary>

| Case | Account exists? |
|---|---|
| RuntimeException | no |
| checked exception | **yes** |
| checked + `rollbackFor` | no |
| unchecked + `noRollbackFor` | **yes** |
| `Error` | no |
| exception after the transactional call returned | **yes**: committed before the throw |

The caller receives the exception in **every** case.
</details>
