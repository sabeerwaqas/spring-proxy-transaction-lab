# Interview-style practical questions

Try each one, then check the experiment. Answers are kept short; the tests are the proof.

**1.** `OrderService.placeOrder()` (no annotation) calls `this.saveOrder()` (`@Transactional`), which saves an
order and then throws `RuntimeException`. Is the order in the database?
<details><summary>Answer</summary>Yes. Self-invocation: no proxy, no transaction; the repository's own transaction
committed the insert. Exp 04.</details>

**2.** Same, but `placeOrder()` is `@Transactional` too. Now?
<details><summary>Answer</summary>No. `placeOrder` starts the transaction through the proxy; the exception
propagates out of it → rollback. The annotation on `saveOrder` is still ignored. Exp 04.</details>

**3.** A `@Transactional` method throws `IOException`. Commit or rollback?
<details><summary>Answer</summary>Commit (checked exception), then the exception is rethrown. Use
`rollbackFor`. Exp 07.</details>

**4.** Outer `@Transactional` method calls `inventory.reserve()` (`@Transactional`, another bean), which throws;
outer catches and logs it. What does the caller of outer see?
<details><summary>Answer</summary>`UnexpectedRollbackException`, and nothing is saved. The inner interceptor
marked the shared transaction rollback-only. Exp 08.</details>

**5.** How do you make an audit log entry survive the rollback of the business transaction?
<details><summary>Answer</summary>Write it in a `REQUIRES_NEW` method on another bean (exp 10). Note the
second connection, and that it can't see the business transaction's uncommitted rows.</details>

**6.** Why does this throw `LazyInitializationException` in the controller: `service.findOrder(id).getCustomer().getName()`?
<details><summary>Answer</summary>The transaction (and session) ended when `findOrder` returned;
`open-in-view` is false. Map to a DTO inside the transaction, or fetch-join. Exp 15.</details>

**7.** Is a `protected @Transactional` method transactional?
<details><summary>Answer</summary>In Spring 6+ with class-based (CGLIB) proxies: yes, when called from
another bean. Before 6.0: no. With a JDK proxy: only interface methods. Exp 05.</details>

**8.** A `@Service` class is declared `final` and has `@Transactional` methods. What happens?
<details><summary>Answer</summary>With Boot's CGLIB default, the application fails to start: "Could not
generate CGLIB subclass". Exp 05.</details>

**9.** You call an external payment API inside a `@Transactional` method; afterwards a stock check fails. Problems?
<details><summary>Answer</summary>The customer is charged though the order rolls back, and a DB connection is
held during the HTTP call. Charge after commit (`afterCommit` / `AFTER_COMMIT` listener) or use an outbox.
Exp 19.</details>

**10.** Two requests deposit 10 into the same account at the same time using `findById` + `setBalance` +
commit. Final balance from 100?
<details><summary>Answer</summary>Possibly 110: a lost update. Fix with `SELECT … FOR UPDATE`, `@Version`, or
an atomic `UPDATE … SET balance = balance + 10`. Exp 18.</details>

**11.** `@Transactional(readOnly = true)` method calls a `@Transactional` (read-write) method on another bean,
which modifies an entity. Saved?
<details><summary>Answer</summary>No (in this stack). The inner method joins the read-only transaction; its
flags win; the change is never flushed. Exp 14.</details>

**12.** You publish an event in a `@Transactional` method; an `AFTER_COMMIT` listener calls
`auditRepository.save(...)`. Is the audit row saved?
<details><summary>Answer</summary>No. The listener runs after commit but still "participates" in the finished
transaction. Annotate the listener `@Transactional(propagation = REQUIRES_NEW)`. Exp 17.</details>

**13.** How do you check at runtime whether code runs in a transaction?
<details><summary>Answer</summary>`TransactionSynchronizationManager.isActualTransactionActive()` and
`getCurrentTransactionName()`; or the `JpaTransactionManager` debug log. Exp 03, debugging-guide.md.</details>

**14.** A `@PostConstruct` method calls a `@Transactional` method of the same bean. Transaction?
<details><summary>Answer</summary>No: self-invocation, and the proxy does not exist yet. Calling another
bean's transactional method from `@PostConstruct` does get one. Exp 06.</details>

**15.** Your app has two databases. A `@Transactional` method writes to both and throws. What's rolled back?
<details><summary>Answer</summary>Only the database of the transaction manager that annotation selected.
Exp 20. Atomic writes across two databases need JTA/XA, or a design that avoids it (outbox, idempotent
retries).</details>
