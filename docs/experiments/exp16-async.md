# Experiment 16: @Async and threads

**Code:** `com.txlab.exp16_async` · **Test:** `Exp16AsyncTest` · **Run:** `./mvnw test -Dtest=Exp16*`

`AsyncConfig` enables `@Async`. Boot's executor threads are named `task-N`.

## Predict
1. Inside a `@Transactional` method: transaction state on (a) the same thread, (b) an `@Async` method,
   (c) `CompletableFuture.supplyAsync`.
2. After inserting an account (not committed), the `@Async` method counts accounts. Result?
3. `@Async @Transactional openAccountAsync`: transaction? which thread?
4. Outer `@Transactional` waits for `openAccountAsync`, saves its own account, throws. Which accounts remain?

<details><summary><b>Answers (verified)</b></summary>

1. (a) active · (b) **not active**, thread `task-N` · (c) not active.
2. **0**, and 1 on the calling thread.
3. Active, own transaction named `AsyncWorker.openAccountAsync`, on `task-N`. The async interceptor runs
   before the transaction interceptor, so the transaction begins on the new thread.
4. Only `alice-async`. The outer rollback can't reach another thread's committed transaction.
</details>

## Lesson
Transactions are thread-local. Never pass managed entities to other threads; pass ids. To start async work
only after commit, combine `@TransactionalEventListener(AFTER_COMMIT)` with `@Async` (see exp 17 for the
listener part).
