# Experiment 11: NESTED and savepoints

**Code:** `com.txlab.exp11_nested` · **Test:** `Exp11NestedTest` · **Run:** `./mvnw test -Dtest=Exp11*`

## Scenario
- `NestedJpaService.outerCallsNested`: `@Transactional`, saves an audit row, calls a `NESTED` method on another bean, using the app's `JpaTransactionManager`.
- `NestedJdbcDemo`: the same idea with `TransactionTemplate`s over a `DataSourceTransactionManager` (created with
  `new`, not a bean). In one run the nested step fails and the outer catches; in another the nested step succeeds
  and the outer fails.

## Predict
What does NESTED do with the JPA manager? Which audit rows remain in each JDBC case?

<details><summary><b>Answers (verified)</b></summary>

- JPA: `NestedTransactionNotSupportedException: Transaction manager does not allow nested transactions by default
  - specify 'nestedTransactionAllowed' property with value 'true'`. The outer transaction rolls back too (0 rows).
- JDBC, nested fails and is caught: rows `outer`, `outer-after`; the nested insert was rolled back to the savepoint.
- JDBC, nested ok and outer fails: **0** rows. Releasing a savepoint is not a commit.
</details>

## Notes
Setting `nestedTransactionAllowed=true` on `JpaTransactionManager` is possible; Spring's documentation warns the
savepoint then covers the JDBC connection only, not the EntityManager's state. *Not demonstrated here.*
Use NESTED for "try this step, undo just it on failure, but keep its fate tied to the outer transaction".
Use REQUIRES_NEW for "this must survive whatever the outer does".
