# Experiment 04: Self-invocation

**Code:** `com.txlab.exp04_self_invocation` · **Test:** `Exp04SelfInvocationTest` · **Run:** `./mvnw test -Dtest=Exp04*`

## Scenario
`AccountBatchService.openThenFail(owner)` is `@Transactional`: save an account, then throw `IllegalStateException`.
It is called five ways: directly through the proxy; via `this` from a non-transactional method; via another bean
(`AccountWriter`); via an injected `@Lazy` reference to itself; inside a `TransactionTemplate`.
Also: an outer `@Transactional` method calls a `REQUIRES_NEW` method via `this` and via `self`.

## Predict
For each of the five ways: does the account exist afterwards? For the REQUIRES_NEW pair: which transaction name
does the inner method see?

## Inspect
In the log, compare `openThenFail` (one `Creating new transaction ... openThenFail` then `Rolling back`) with
`openThenFailViaThis` (only `Creating new transaction ... SimpleJpaRepository.save` then `Committing`).

<details><summary><b>Answers (verified)</b></summary>

| Call | Account exists? | Why |
|---|---|---|
| through proxy | no | rolled back |
| via `this` | **yes** | no transaction; `save()` committed in the repository's own transaction |
| other bean | no | goes through `AccountWriter`'s proxy |
| `@Lazy` self reference | no | goes through its own proxy |
| `TransactionTemplate` | no | programmatic transaction, no proxy needed |

REQUIRES_NEW via `this`: inner sees **`AccountBatchService.outerCallsRequiresNewViaThis`**, so it silently joined.
Via `self`: inner sees `AccountBatchService.requiresNewProbe`, a real new transaction.
</details>

## Which fix?
1. **Another bean** (preferred): clear boundaries; the transactional unit gets a name.
2. **Self reference**: works, but signals the class does two jobs.
3. **`TransactionTemplate`**: explicit and proxy-free. Good when the boundary is a few lines inside a method.
(`AopContext.currentProxy()` with `exposeProxy=true` also exists; it is not demonstrated here and couples your
code to Spring AOP.)
