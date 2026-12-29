# Transaction fundamentals

## What happens on a `@Transactional` call (verified call path, experiment 03)

```
caller
 └─ DepositService$$SpringCGLIB$$0.callPath           the proxy (a generated subclass)
     └─ CglibAopProxy$DynamicAdvisedInterceptor.intercept
         └─ ReflectiveMethodInvocation.proceed          walks the chain of advisors
             └─ TransactionInterceptor.invoke
                 └─ TransactionAspectSupport.invokeWithinTransaction
                     │   1. read @Transactional attributes (propagation, isolation, readOnly, rollback rules)
                     │   2. choose the PlatformTransactionManager (JpaTransactionManager here)
                     │   3. tm.getTransaction(...)  → begin, join, suspend+begin, or fail (by propagation)
                     │   4. bind EntityManager + JDBC connection to the CURRENT THREAD
                     ├─ ... ReflectiveMethodInvocation.proceed → your method runs
                     │   5a. returns normally → tm.commit()  (flush, then COMMIT, unless rollback-only)
                     │   5b. throws → rollback rules decide: tm.rollback() or tm.commit(), then rethrow
                     └─ 6. unbind thread resources, resume any suspended transaction
```

The log lines that match each step (from `application.yml` loggers):

| Step | Log line |
|---|---|
| 3 begin | `Creating new transaction with name [com.txlab...Service.method]: PROPAGATION_REQUIRED,ISOLATION_DEFAULT` |
| 3 join | `Participating in existing transaction` |
| 3 suspend | `Suspending current transaction, creating new transaction with name [...]` |
| interceptor | `Getting transaction for [...]` / `Completing transaction for [...]` (TRACE) |
| 5a | `Committing JPA transaction on EntityManager [...]` |
| 5b | `Rolling back JPA transaction on EntityManager [...]` |
| participant fails | `Participating transaction failed - marking existing transaction as rollback-only` |

## The transaction belongs to the THREAD

Spring stores the current transaction in thread-locals (`TransactionSynchronizationManager`). So:
- any code on the same thread, in any bean, called during the method, sees the same transaction;
- code on another thread (`@Async`, executors, `CompletableFuture.supplyAsync`) does not (experiment 16).

## The transaction name

By default it is the fully qualified name of the method that **started** the transaction. A method that joins
reports the starter's name. The lab uses this everywhere via `TxSnapshot.shortName()` to show which
transaction code actually runs in.

## JPA inside a transaction (experiment 13)

- Entities loaded inside the transaction are **managed**: Hibernate remembers their original state.
- At commit Hibernate **flushes**: it compares each managed entity with its original state and sends UPDATEs for
  the changes (**dirty checking**). That is why `account.deposit(x)` without `save()` is persisted (exp 03).
- **flush ≠ commit.** Flush sends SQL on the transaction's connection. Other connections see nothing until COMMIT.
- Hibernate also flushes automatically before a JPQL query that might read changed data (FlushMode AUTO).
- `IDENTITY` ids (used here) make `save()` of a NEW entity send the INSERT immediately, to get the id.
- After the transaction, entities are **detached**: changes to them do nothing, and lazy associations fail.

## Repository methods are transactional on their own

`SimpleJpaRepository` methods are `@Transactional` (reads with `readOnly = true`). With no transaction around,
each repository call is its own short transaction that commits immediately. This is what turns many proxy bugs into
**partial commits** instead of "nothing saved" (experiments 04, 09).
