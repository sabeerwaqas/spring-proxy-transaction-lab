# Rollback rules (experiments 07, 08)

## Default rule

| Thrown out of the `@Transactional` method | Result |
|---|---|
| `RuntimeException` (unchecked) | rollback |
| `Error` | rollback |
| checked `Exception` | **commit**, then the exception is rethrown |
| nothing (normal return) | commit, unless the transaction is marked rollback-only |

The exception always reaches the caller. Rollback rules decide only commit vs rollback.

## Changing the rule

- `@Transactional(rollbackFor = PaymentDeclinedException.class)` → checked exception rolls back.
- `@Transactional(noRollbackFor = FraudSuspectedException.class)` → that runtime exception commits.
- Rules match subclasses too.
- Spring Framework 6.2+ also offers `@EnableTransactionManagement(rollbackOn = RollbackOn.ALL_EXCEPTIONS)` to
  roll back on every exception globally. *Not demonstrated in this lab.*

## The interceptor only sees exceptions that LEAVE a proxied method

| Situation | Verified result |
|---|---|
| exception thrown and caught inside the same method | commit (exp 08) |
| caught exception came from a **non-transactional** bean | commit (exp 08) |
| caught exception came from a **transactional bean that joined** (REQUIRED) | the inner interceptor already marked the shared transaction rollback-only → `UnexpectedRollbackException` at the outer commit, nothing saved (exp 08) |
| caught exception came from a repository call (e.g. duplicate key) | same as above: `UnexpectedRollbackException` (exp 08) |
| caught exception came from a `REQUIRES_NEW` bean | only the inner transaction rolled back; outer commits (exp 08) |
| exception thrown after the transactional call returned | too late: already committed (exp 07) |

## Rollback without an exception

`TransactionAspectSupport.currentTransactionStatus().setRollbackOnly()` in the method that **started** the
transaction → silent rollback, normal return, no exception (exp 08). If a **participant** marks it, the
starter gets `UnexpectedRollbackException` at commit, because it was about to commit something that cannot be
committed.
