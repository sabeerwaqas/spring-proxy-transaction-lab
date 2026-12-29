# Experiment 01: What does Spring actually inject?

**Code:** `com.txlab.exp01_proxy_basics` · **Test:** `Exp01ProxyBasicsTest` · **Run:** `./mvnw test -Dtest=Exp01*`

## Scenario

| | Object | How it's obtained |
|---|---|---|
| A | `GreetingService`: `@Service`, no annotated methods | injected |
| B | `AccountOpeningService`: `@Service`, one `@Transactional` method | injected |
| C | `AccountRepository`: interface extending `JpaRepository` | injected |
| D | `AccountOpeningService` | `new AccountOpeningService(accountRepository)` |

## Predict
For each of A–D: proxy or not? JDK or CGLIB? What does `getClass().getName()` print? Why?
Bonus: C is an interface nobody implemented. Where does the object come from?

## Run and inspect
- Run the test; find the `---- A: ...` blocks printed by `printWhatSpringInjected`.
- Debug it with a breakpoint on the first `println`. In Variables, compare `accountOpeningService` with `handMade`:
  the proxy's own fields (`accounts`) are `null`, and it has `CGLIB$CALLBACK_n` fields instead.
- Expand `accountRepository` → field `h` (the JDK `InvocationHandler`) → `advised` → `targetSource`.

<details><summary><b>Answers (verified)</b></summary>

| | Proxy? | Class printed | Why |
|---|---|---|---|
| A | no | `com.txlab.exp01_proxy_basics.GreetingService` | nothing to add (no advice matches), so Spring registers the object itself |
| B | CGLIB | `...AccountOpeningService$$SpringCGLIB$$0`, superclass `AccountOpeningService`, interfaces `SpringProxy, Advised, Factory` | `@Transactional` matched → proxy; Boot defaults to class-based proxies |
| C | JDK | `jdk.proxy2.$Proxy140` (number varies), interfaces `AccountRepository, Repository, TransactionalProxy, Advised, DecoratingProxy`, target `SimpleJpaRepository` | Spring Data generated the implementation at startup: a JDK proxy over its `SimpleJpaRepository` |
| D | no | `com.txlab.exp01_proxy_basics.AccountOpeningService` | `new` bypasses Spring completely |
</details>

## Takeaway
The type you declare (`AccountOpeningService`) is not the class you get. Whether you get a proxy depends on
whether any advice applies to the bean.
