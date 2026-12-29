# Debugging guide: investigating proxies and transactions in any codebase

## 1. Turn on the three loggers (safe in any environment, noisy in production)

```yaml
logging:
  level:
    org.springframework.orm.jpa.JpaTransactionManager: debug     # begin / join / suspend / commit / rollback
    org.springframework.transaction.interceptor: trace           # which method the interceptor wraps
    org.hibernate.SQL: debug                                     # the SQL, in order
```
For `DataSourceTransactionManager` (plain JDBC) use `org.springframework.jdbc.datasource.DataSourceTransactionManager`.
Then read the log for one request top to bottom. Every SQL line should sit between a "Creating new transaction"
and a "Committing"/"Rolling back". SQL outside such a pair runs in a repository's own mini-transaction
or in auto-commit.

## 2. Is this bean a proxy? Which kind?

| Technique | Where | Category |
|---|---|---|
| look at the class name in the debugger's Variables view (`$$SpringCGLIB$$`, `$Proxy`) | IDE | normal debugging |
| `AopUtils.isAopProxy(bean)`, `isJdkDynamicProxy`, `isCglibProxy` | tests, diagnostics | public API, fine |
| `AopUtils.getTargetClass(bean)` | tests, diagnostics | public API, fine |
| `((Advised) bean).getAdvisors()`: which advice is attached | tests, debugger "evaluate" | public API, for diagnostics |
| `AopTestUtils.getTargetObject(bean)` | tests only | test utility |
| `applicationContext.getBean(...)` then inspect | tests, debugger | fine in tests; avoid service-locator style in app code |

Do not write application logic that branches on "am I a proxy", unwraps proxies, or calls the target directly.
That bypasses the behaviour the proxy exists for (experiments 02 and 05 show the result).

## 3. Is a transaction active right here?

```java
TransactionSynchronizationManager.isActualTransactionActive()     // is a real transaction running?
TransactionSynchronizationManager.getCurrentTransactionName()     // which method started it?
TransactionSynchronizationManager.isCurrentTransactionReadOnly()
TransactionSynchronizationManager.isSynchronizationActive()       // true even for SUPPORTS without a transaction
```
Evaluate them in the debugger ("Evaluate expression") at a breakpoint. Public API, read-only, safe.
`TransactionAspectSupport.currentTransactionStatus()` works only inside a `@Transactional` method and throws
otherwise. Use it to call `setRollbackOnly()` or check `isRollbackOnly()`, not as a general probe.

## 4. Breakpoints that show the machinery

| Breakpoint | What you learn |
|---|---|
| first line of your service method | Frames view = the call path (see transaction-fundamentals.md). No `TransactionInterceptor` frame → no transaction from this call |
| `TransactionAspectSupport.invokeWithinTransaction` | inspect `txAttr` (propagation, readOnly, rollback rules) and the chosen `tm` |
| `AbstractPlatformTransactionManager.getTransaction` | new vs existing transaction decision (`handleExistingTransaction`) |
| `AbstractPlatformTransactionManager.processRollback` / `processCommit` | the end of the transaction; `unexpectedRollback` flag |
| `TransactionAspectSupport.completeTransactionAfterThrowing` | which exception arrived and whether `rollbackOn(ex)` is true |

In IntelliJ, add "Step Filters" exceptions or use "Force Step Into" to enter Spring classes. Download
sources (Maven: "Download Sources") so the frames are readable.

## 5. A checklist for "my @Transactional doesn't work"

1. Is the call coming from **another bean** through an injected reference? (not `this.`, not `new`, not a
   `@PostConstruct` of the same class) → exp 04, 05, 06
2. Is the method **public/protected/package-private, non-final, non-static**, in a **non-final class**? → exp 05
3. Is it the **right `@Transactional`** (`org.springframework.transaction.annotation`, not `jakarta.transaction`)?
   *Spring supports both, but the attributes differ; prefer Spring's.*
4. Which **thread** runs the code? → exp 16, 17
5. Does an **outer** transaction already exist and change the behaviour? (join, read-only, rollback-only) → exp 08, 14
6. Is the exception **checked**, **caught**, or thrown **after** commit? → exp 07, 08
7. Is the change on a **managed** entity, and does the flush happen? (detached? read-only? flush vs commit?) → exp 13, 14
8. With several data sources: which **transaction manager** did the annotation pick? → exp 20
9. Is the table **InnoDB**? (MyISAM ignores transactions)

## 6. Reading the WowBuddies-style service layer

For each public service method: note the annotation, then follow every call to another bean. Write the chain
like `CallService.end [REQUIRED, starts] → RequestService.endCall [joins] → EarningsService.recordEarning
[joins]`. One transaction, so a failure anywhere rolls back everything, including caught failures.
