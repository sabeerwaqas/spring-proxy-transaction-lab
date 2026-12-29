# Propagation (experiments 09–12)

Propagation answers: *"a transaction may already be running on this thread; what should this method do?"*

| Propagation | No transaction running | Transaction running | Verified in |
|---|---|---|---|
| `REQUIRED` (default) | start one | **join** it | 09 |
| `REQUIRES_NEW` | start one | **suspend** it, start a new one (new connection), resume afterwards | 10 |
| `NESTED` | start one | savepoint inside it, **if the transaction manager supports it** | 11 |
| `SUPPORTS` | run without (synchronization still active) | join | 12 |
| `NOT_SUPPORTED` | run without | suspend it, run without | 12 |
| `MANDATORY` | `IllegalTransactionStateException` | join | 12 |
| `NEVER` | run without | `IllegalTransactionStateException` | 12 |

Propagation is applied by the interceptor, so it only matters on calls that **go through a proxy**. A
`REQUIRES_NEW` method called via `this.` silently joins the caller's transaction (experiment 04).

## Consequences worth remembering

- **Joining means sharing fate.** A failure in any participant rolls back everyone, even if you catch it
  (rollback-only, exp 08).
- **REQUIRES_NEW commits independently**, before the caller continues. If the caller later rolls back, the inner
  work stays (exp 10: audit log).
- **REQUIRES_NEW uses a second connection** and cannot see the caller's uncommitted rows (exp 10). Two
  connections per request can also exhaust the pool under load, and the inner transaction can block on locks
  the outer one holds. *That lock case is not demonstrated here.*
- **NESTED** with `JpaTransactionManager` (default config) → `NestedTransactionNotSupportedException`. With
  `DataSourceTransactionManager` it uses JDBC savepoints: a failed nested step is undone alone, but a successful
  nested step is still lost if the outer transaction rolls back (exp 11).
- **Read-only + joining:** the transaction's flags come from whoever started it (exp 14).
