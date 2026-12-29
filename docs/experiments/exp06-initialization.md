# Experiment 06: Transactions during startup

**Code:** `com.txlab.exp06_initialization` · **Test:** `Exp06InitializationTest` · **Run:** `./mvnw test -Dtest=Exp06*`

## Scenario
`InitTimeCaller` records transaction state from its `@PostConstruct` (calling its own `@Transactional` method,
and `InitTimeTarget.probe()` on another bean), and again from an `ApplicationReadyEvent` listener.
`TransactionalPostConstructBean` has `@PostConstruct @Transactional void init()`.

## Predict
Four snapshots from `InitTimeCaller`, one from `TransactionalPostConstructBean`: active or not?

<details><summary><b>Answers (verified)</b></summary>

| Call | Active? | Why |
|---|---|---|
| `@PostConstruct` → own method | no | self-invocation; the proxy doesn't exist yet either |
| `@PostConstruct` → other bean | **yes** | the dependency was fully built, proxy included, before injection |
| `@PostConstruct @Transactional` itself | no | lifecycle callbacks run on the raw target, before proxying |
| ready event → own method | no | timing isn't the issue; the `this.` path is |
| ready event → other bean | yes | |
</details>

## Compare with your backend
A seeder that runs as `ApplicationRunner` and calls **another** bean's `@Transactional` method, or uses a
`TransactionTemplate`, is correct. Moving that work into a `@PostConstruct` of a bean calling its own methods
would silently lose the transaction.
