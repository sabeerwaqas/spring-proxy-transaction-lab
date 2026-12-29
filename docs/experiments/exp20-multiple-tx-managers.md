# Experiment 20: Multiple databases and transaction managers

**Code (test sources):** `com.txlab.exp20_multiple_tx_managers` · **Tests:** `Exp20MultipleTransactionManagersTest`,
`Exp20AmbiguousManagersTest` · **Run:** `./mvnw test -Dtest='Exp20*'`

Second database: `txlab_reporting`. `TwoTransactionManagersConfig` (a `@TestConfiguration`, imported only here)
declares a `@Primary` `JpaTransactionManager` named `transactionManager` and a `reportingTransactionManager`
(`DataSourceTransactionManager`). `MonthEndService` writes an account (JPA, main DB) and a report row (JDBC,
reporting DB), then throws.

## Predict
1. Which transaction manager beans exist? Did Spring Boot's own one survive?
2. `@Transactional` (default): which writes survive the exception?
3. `@Transactional("reportingTransactionManager")`: which survive?
4. Two managers, neither `@Primary`, plain `@Transactional`: what happens, and when?

<details><summary><b>Answers (verified)</b></summary>

1. Exactly `transactionManager` and `reportingTransactionManager`. Boot's auto-configured one backed off as soon as
   we declared one; that's why the JPA one has to be declared by hand.
2. Account rolled back; report row **survives**. The JPA manager doesn't control the reporting connection, so
   that insert auto-committed.
3. Report row rolled back; account **survives**. `save()` ran in its own JPA transaction.
4. Context starts fine; the **first call** throws `NoUniqueBeanDefinitionException`.
</details>

## Options for atomic work across two databases
JTA/XA transaction manager (heavy, not demonstrated); design so one database is the source of truth and the
other is updated from an outbox; or accept and compensate. `ChainedTransactionManager` is deprecated and is not
atomic either.
