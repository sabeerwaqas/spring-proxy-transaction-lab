# Experiment 14: Read-only transactions

**Code:** `com.txlab.exp14_read_only` · **Test:** `Exp14ReadOnlyTest` · **Run:** `./mvnw test -Dtest=Exp14*`

## Predict
1. `readOnly = true` method modifies a managed entity (no save). Persisted? Error?
2. `readOnly = true` method calls `save()` of a new entity (immediate INSERT because of IDENTITY ids).
3. Read-write outer → read-only inner modifies an entity. Persisted? What does the inner see as `readOnly`?
4. Read-only outer → read-write inner modifies an entity.

<details><summary><b>Answers (verified: Spring 7.1, Hibernate 7.4, MariaDB driver, MariaDB 11.4)</b></summary>

1. Not persisted, **no error**: Spring switches Hibernate's flush off for read-only transactions.
2. `DataAccessResourceFailureException`: `Cannot execute statement in a READ ONLY transaction`. The JDBC
   connection was set read-only and MariaDB enforced it.
3. Persisted (150). The inner sees `readOnly = false`: a joining method inherits the transaction as it is.
4. **Lost** (100), no error. The inner sees `readOnly = true`.
</details>

## Lesson
`readOnly` is a property of the **transaction**, decided by the method that starts it. It is an optimisation
and a safety net, not a permission system. Results 1 and 2 depend on the JPA provider and driver.
