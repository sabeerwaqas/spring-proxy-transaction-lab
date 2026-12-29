# Spring Proxy & Transaction Lab

A hands-on laboratory for understanding **Spring AOP proxies** and **`@Transactional`** by running real code
against a real database, not by reading definitions.

**20 experiments · 113 integration tests · real MariaDB · every documented result is asserted by a test.**

Each experiment follows the same loop: **predict → run → inspect the logs and database → explain → check
against the test.** The worksheets hide the answers in collapsible sections so you can predict first.

## Stack

| | |
|---|---|
| Java | 17 |
| Spring Boot | 4.2.0 (Spring Framework 7.1, Hibernate 7.4, Spring Data JPA 4.2) |
| Database | MariaDB 11.4 via Docker Compose, host port **3310** |
| Schema | Flyway (`src/main/resources/db/migration`) |
| Tests | JUnit 5 + `@SpringBootTest` against the real database |

## Quick start

```bash
docker compose up -d                      # MariaDB: databases txlab, txlab_test, txlab_reporting
./mvnw test                               # all 113 tests, ~2 minutes   (Windows: mvnw.cmd test)
./mvnw test -Dtest='Exp04*'               # one experiment
./mvnw spring-boot:run                    # the app on http://localhost:8090
```

Inspect the database directly:

```bash
docker exec -it txlab-mariadb-1 mariadb -utxlab -ptxlab txlab_test
```

Start over: `docker compose down -v && docker compose up -d`.
Setup problems: [docs/troubleshooting.md](docs/troubleshooting.md).

## Where to start

1. [docs/learning-roadmap.md](docs/learning-roadmap.md): the order, and what "mastered" means at each stage.
2. [docs/proxy-fundamentals.md](docs/proxy-fundamentals.md) and [docs/transaction-fundamentals.md](docs/transaction-fundamentals.md): the two mental models.
3. The experiments, in order (table below).
4. [docs/scenario-matrix.md](docs/scenario-matrix.md): every scenario on one page, for revision.
5. [docs/debugging-guide.md](docs/debugging-guide.md): how to investigate a real codebase.
6. [docs/revision-checklist.md](docs/revision-checklist.md) and [docs/interview-questions.md](docs/interview-questions.md).

## Experiments

| # | Topic | Worksheet | Tests |
|---|---|---|---|
| 01 | What Spring injects: plain bean, CGLIB proxy, JDK proxy, `new` | [exp01](docs/experiments/exp01-proxy-basics.md) | 5 |
| 02 | How proxies are built; JDK vs CGLIB; advisors; custom `@Aspect`; `proxy-target-class` | [exp02](docs/experiments/exp02-proxy-creation.md) | 11 |
| 03 | Inside a `@Transactional` call; dirty checking; call path through the interceptor | [exp03](docs/experiments/exp03-transaction-basics.md) | 6 |
| 04 | Self-invocation, and three fixes | [exp04](docs/experiments/exp04-self-invocation.md) | 8 |
| 05 | private / protected / package-private / final / static methods, final classes, `new`, the target | [exp05](docs/experiments/exp05-interception-limits.md) | 12 |
| 06 | `@PostConstruct`, startup, `ApplicationReadyEvent` | [exp06](docs/experiments/exp06-initialization.md) | 4 |
| 07 | Rollback rules: checked vs unchecked, `rollbackFor`, `noRollbackFor`, `Error`, after commit | [exp07](docs/experiments/exp07-rollback-rules.md) | 6 |
| 08 | Swallowed exceptions, rollback-only, `UnexpectedRollbackException` | [exp08](docs/experiments/exp08-rollback-only.md) | 6 |
| 09 | `REQUIRED` across beans: bank transfer (+ HTTP controller) | [exp09](docs/experiments/exp09-required.md) | 5 |
| 10 | `REQUIRES_NEW`: audit log that survives rollback | [exp10](docs/experiments/exp10-requires-new.md) | 3 |
| 11 | `NESTED`: JPA vs JDBC savepoints | [exp11](docs/experiments/exp11-nested.md) | 3 |
| 12 | `MANDATORY`, `SUPPORTS`, `NOT_SUPPORTED`, `NEVER` | [exp12](docs/experiments/exp12-propagation-modes.md) | 4 |
| 13 | Persistence context, flush vs commit, first-level cache, detached entities | [exp13](docs/experiments/exp13-persistence-context.md) | 5 |
| 14 | Read-only transactions | [exp14](docs/experiments/exp14-read-only.md) | 4 |
| 15 | Lazy loading outside the transaction | [exp15](docs/experiments/exp15-lazy-loading.md) | 4 |
| 16 | `@Async` and threads | [exp16](docs/experiments/exp16-async.md) | 4 |
| 17 | Event listeners and `@Scheduled` jobs | [exp17](docs/experiments/exp17-events-scheduling.md) | 6 |
| 18 | Isolation levels, lost updates, pessimistic and optimistic locking | [exp18](docs/experiments/exp18-isolation.md) | 6 |
| 19 | External API calls inside transactions; after-commit callbacks; outbox | [exp19](docs/experiments/exp19-external-calls.md) | 6 |
| 20 | Multiple databases and transaction managers | [exp20](docs/experiments/exp20-multiple-tx-managers.md) | 4 |

(+1 foundation smoke test.)

## How the code is organised

```
src/main/java/com/txlab/
  domain/                    shared entities + repositories: Account, Payment, PurchaseOrder, InventoryItem,
                             AuditLog, OutboxMessage
  support/                   TxSnapshot (transaction state of the current thread), CallStack, ProxyInspector
  expNN_<topic>/             the code under study for experiment NN, and nothing else
src/test/java/com/txlab/
  LabIntegrationTest.java    base class: @SpringBootTest, empties tables before each test, SQL helpers.
                             Deliberately NOT @Transactional. Read its Javadoc.
  expNN_<topic>/ExpNN*Test   the experiment's assertions = the verified answers
  exp20_multiple_tx_managers/  test-only code (a second transaction manager would change every other experiment)
docs/                        concepts, worksheets, scenario matrix, debugging guide, revision material
```

**Naming:** experiment `NN` = package `com.txlab.expNN_<topic>` = test `ExpNN<Topic>Test` = worksheet
`docs/experiments/expNN-<topic>.md`. Each experiment owns its classes, so changing one never changes another.

**Tools used throughout:**
- `TxSnapshot.capture()` records `isActualTransactionActive()`, the transaction name (the method that started
  it), the read-only flag, and the thread. Services return it so tests can assert on it.
- `application.yml` enables three loggers: Hibernate SQL, `TransactionInterceptor` (TRACE), and
  `JpaTransactionManager` (DEBUG). Together they print every begin, join, suspend, commit and rollback.
- Tests check outcomes with plain SQL through `JdbcTemplate` on a thread with no transaction, so they see only
  what was really committed.

See [CHANGELOG.md](CHANGELOG.md) for history.
