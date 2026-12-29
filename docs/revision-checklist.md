# Revision checklist

Answer out loud **without looking**, then check with the linked experiment. A "yes" requires predicting
behaviour, not just reciting it.

## Proxies
- [ ] I can say what `getClass()` prints for an injected `@Service` with `@Transactional`, a plain `@Service`, a
      Spring Data repository, and `new` (exp 01).
- [ ] I can write a JDK proxy with `InvocationHandler` from memory (exp 02).
- [ ] I know why Boot uses CGLIB even when a bean has an interface, and what changes with `proxy-target-class=false` (exp 02).
- [ ] I know which component creates proxies and when, relative to `@PostConstruct` (exp 02, 06).
- [ ] I can list 7 ways a call bypasses the proxy (exp 04, 05, 06).
- [ ] I can explain why a `final` method on a CGLIB proxy can throw `NullPointerException` (exp 05).

## Transactions
- [ ] I can draw the call path from caller to my method through the proxy and `TransactionInterceptor` (exp 03).
- [ ] I can explain why `account.deposit()` without `save()` is persisted, and when it is not (exp 03, 13, 14).
- [ ] I know what a repository call does with and without a surrounding transaction (exp 03).
- [ ] I know flush ≠ commit and can prove it (exp 13).

## Rollback
- [ ] Default rules for unchecked, checked, `Error` (exp 07).
- [ ] The four "caught exception" cases and which one gives `UnexpectedRollbackException` (exp 08).
- [ ] Silent rollback vs `UnexpectedRollbackException` for `setRollbackOnly()` (exp 08).

## Propagation
- [ ] The behaviour of all 7 propagation modes with and without an existing transaction (exp 09–12).
- [ ] Why REQUIRES_NEW can't see the caller's rows (exp 10).
- [ ] What NESTED needs from the transaction manager (exp 11).

## JPA, threads, production
- [ ] Read-only: what it prevents, and what happens when read-only and read-write methods join each other (exp 14).
- [ ] `LazyInitializationException`: cause and two fixes (exp 15).
- [ ] Why `@Async` breaks transactions, and what `@Async @Transactional` gives you (exp 16).
- [ ] `AFTER_COMMIT` listeners: when they run and why a plain write there is lost (exp 17).
- [ ] REPEATABLE READ vs READ COMMITTED on MariaDB; lost update; pessimistic vs optimistic locking (exp 18).
- [ ] Why a DB rollback can't undo an HTTP call; after-commit vs outbox (exp 19).
- [ ] What happens with two transaction managers (exp 20).
