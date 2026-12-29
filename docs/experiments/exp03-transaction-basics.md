# Experiment 03: Inside a @Transactional call

**Code:** `com.txlab.exp03_transaction_basics.DepositService` · **Test:** `Exp03TransactionBasicsTest`
· **Run:** `./mvnw test -Dtest=Exp03*`

## Scenario
`depositWithTransaction` and `depositWithoutTransaction` have identical bodies: load the account, call
`deposit(50)`, **never call `save()`**. `openAccountWithoutTransaction` calls `accounts.save(...)` with no
annotation on the service. `callPath()` returns the stack frames that led to it.

## Predict
1. Inside `depositWithTransaction`: active? transaction name?
2. Balance in the DB after each deposit method (start: 100)?
3. Is bob's account saved by `openAccountWithoutTransaction`? Is a transaction active inside it?
4. Which frames are between the test and `callPath`?

## Inspect
In the test output, find for `depositWithTransaction`:
`Creating new transaction with name [...DepositService.depositWithTransaction]` → `select ... from account` →
`update account set balance=?` → `Committing JPA transaction`. For `depositWithoutTransaction` the `select`
appears inside a transaction named `SimpleJpaRepository.findById`, and **no update** follows.

<details><summary><b>Answers (verified)</b></summary>

1. Active, name `com.txlab.exp03_transaction_basics.DepositService.depositWithTransaction`, not read-only.
2. With transaction: **150** (dirty checking: Hibernate flushes the change at commit). Without: **100**: the
   entity was detached the moment `findById` (its own transaction) returned.
3. Saved, yes; active inside the service method, no. `SimpleJpaRepository.save` is itself `@Transactional`.
4. Bottom-up: `Exp03…Test` → `DepositService$$SpringCGLIB$$0.callPath` → `CglibAopProxy$DynamicAdvisedInterceptor.intercept`
   → `ReflectiveMethodInvocation.proceed` → `TransactionInterceptor.invoke` →
   `TransactionAspectSupport.invokeWithinTransaction` → `TransactionInterceptor$1.proceedWithInvocation` →
   `ReflectiveMethodInvocation.proceed` → `invokeJoinpoint` → `AopUtils.invokeJoinpointUsingReflection` →
   `DepositService.callPath`.
</details>
