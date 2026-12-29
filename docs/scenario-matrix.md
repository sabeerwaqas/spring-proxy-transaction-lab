# Scenario matrix

Every row is asserted by an integration test (last column). Environment: Spring Boot 4.2.0 / Spring Framework 7.1,
CGLIB proxies (Boot default), `JpaTransactionManager`, Hibernate 7.4, MariaDB 11.4 InnoDB (REPEATABLE READ).

Legend for **Failure kind**: **P** = proxy interception does not happen · **T** = transaction not created / not the
one you expect · **R** = rollback-rule behaviour · **J** = JPA/persistence-context behaviour · **D** = database-level
behaviour · **E** = external/system boundary · **OK** = works as people expect (included because people doubt it).

**Depends on**: V = Spring version · PT = proxy type · TM = transaction manager · C = configuration · DB = database.

## Proxy interception

| # | Scenario | Intercepted? | Transaction | Outcome | Kind | Why | Fix | Depends on | Test |
|---|---|---|---|---|---|---|---|---|---|
| 1 | `this.txMethod()` from a non-tx method | no | none (repo calls make their own) | partial commit: row survives the exception | P | call never leaves the target | move to another bean / self proxy / `TransactionTemplate` | – | `Exp04…calledViaThis_noTransaction_rowSurvivesTheException` |
| 2 | `this.requiresNewMethod()` from a tx method | no | joins the outer one silently | inner is not independent | P | annotation never read | call through another bean / self proxy | – | `Exp04…requiresNewViaThis_isIgnored…` |
| 3 | `private @Transactional` | no | none | no transaction | P | cannot be overridden | make it public on another bean | – | `Exp05…privateMethod_notIntercepted` |
| 4 | `protected` / package-private `@Transactional` | **yes** | new | works | OK | Spring 6+: non-public methods supported for class-based proxies | – | V (pre-6.0: not intercepted), PT (JDK proxy: interface methods only) | `Exp05…protectedMethod…`, `…packagePrivateMethod…` |
| 5 | `final` method | no | none | runs on the proxy instance | P | cannot be overridden | remove `final` | PT (CGLIB) | `Exp05…finalMethod_notIntercepted` |
| 6 | `final` method using an injected field | no | none | **NullPointerException** | P | proxy instance's fields are null | remove `final` | PT | `Exp05…finalMethod_runsOnTheProxyInstanceWhoseFieldsAreNull` |
| 7 | `static` method | no | none | no transaction | P | no object to proxy | make it an instance method | – | `Exp05…staticMethod_notIntercepted` |
| 8 | `final` class with `@Transactional` | – | – | **context fails to start** ("Could not generate CGLIB subclass") | P | cannot subclass | remove `final`, or interface + JDK proxy | PT, C | `Exp05FinalClassTest` |
| 9 | object created with `new` | no | none | no transaction, dirty changes lost | P | Spring never saw the object | inject the bean | – | `Exp05…objectCreatedWithNew…`, `Exp01…D_…` |
| 10 | calling the unwrapped target | no | none | no transaction | P | proxy bypassed | call the injected bean | – | `Exp05…targetBehindTheProxy…`, `Exp02…behindTheProxy…` |
| 11 | bean with interface injected by class, `proxy-target-class=false` | – | – | `BeansException` | P | JDK proxy is not an instance of the class | inject the interface, or keep Boot default | C, PT | `Exp02JdkProxyConfigTest` |
| 12 | `@PostConstruct` calling own tx method | no | none | no transaction | P | self-invocation, and the proxy does not exist yet | do the work in another bean / `ApplicationReadyEvent` + other bean | – | `Exp06…postConstruct_callingOwnTransactionalMethod…` |
| 13 | `@PostConstruct @Transactional` on the init method itself | no | none | annotation ignored | P | lifecycle calls the raw target | `TransactionTemplate` inside init, or another bean | – | `Exp06…transactionalOnThePostConstructMethodItself…` |
| 14 | `@PostConstruct` calling **another** bean's tx method | yes | new | works | OK | dependency is fully proxied before injection | – | – (circular references can change this) | `Exp06…postConstruct_callingAnotherBean…` |
| 15 | `ApplicationReadyEvent` listener calling own tx method | no | none | no transaction | P | still self-invocation | other bean | – | `Exp06…afterStartup…` |
| 16 | `@Scheduled @Transactional` method | yes | new on `scheduling-1` | works | OK | scheduler calls the proxy | – | – | `Exp17SchedulingTest` |
| 17 | `@Scheduled` method calling own tx method | no | none | no transaction | P | self-invocation | other bean | – | `Exp17SchedulingTest` |
| 18 | custom `@Aspect` + self-invocation | no | – | advice skipped | P | same proxy mechanism as transactions | same fixes | – | `Exp02…customAspectSeesCallsThroughTheProxy…` |

## Transaction creation, boundaries and propagation

| # | Scenario | Transaction | Outcome | Kind | Why | Fix | Depends on | Test |
|---|---|---|---|---|---|---|---|---|
| 19 | non-tx method modifies an entity loaded by the repository | each repo call its own | **change lost**, no error | T/J | entity detached when `findById` returned | `@Transactional` on the service method | – | `Exp03…sameCodeWithoutTransactionLosesTheChange` |
| 20 | non-tx service calling repository `save` | repository's own | committed immediately | OK | `SimpleJpaRepository` is `@Transactional` | – | – | `Exp03…repositoryMethodStartsItsOwnTransaction…` |
| 21 | transfer without outer tx; credit fails | debit and credit separate | **debit committed, money gone** | T | no shared transaction | `@Transactional` on the use-case method | – | `Exp09…withoutOuterTransaction…moneyDisappears` |
| 22 | transfer with outer tx; credit fails | one (REQUIRED joins) | all rolled back | OK | shared transaction | – | – | `Exp09…creditFails_debitIsRolledBackToo` |
| 23 | REQUIRES_NEW audit, outer fails | two | audit committed, order rolled back | OK | independent commit | – | – | `Exp10…outerRollsBack_innerAlreadyCommitted` |
| 24 | REQUIRES_NEW reads outer's uncommitted row | two connections | sees 0 rows | D | isolation between connections | pass data as arguments | DB | `Exp10…innerTransactionCannotSeeOuterUncommittedRows` |
| 25 | NESTED with `JpaTransactionManager` | – | `NestedTransactionNotSupportedException`, outer rolled back | T | JPA TM disallows nested by default | `DataSourceTransactionManager` / REQUIRES_NEW / redesign | TM, C | `Exp11…jpaTransactionManager_refusesNested` |
| 26 | NESTED with JDBC TM, nested fails, caught | one + savepoint | nested undone, outer commits | OK | ROLLBACK TO SAVEPOINT | – | TM | `Exp11…failedNestedStepIsUndone…` |
| 27 | NESTED with JDBC TM, nested ok, outer fails | one + savepoint | everything rolled back | T | savepoint release is not a commit | REQUIRES_NEW if it must survive | TM | `Exp11…nestedWorkIsLostIfOuterRollsBack` |
| 28 | MANDATORY without tx / NEVER inside tx | – | `IllegalTransactionStateException` | T | by definition | – | – | `Exp12…` |
| 29 | SUPPORTS without tx | none, synchronization active | runs without | T | by definition | – | – | `Exp12…supports` |
| 30 | NOT_SUPPORTED inside tx | suspended | runs without | T | by definition | – | – | `Exp12…notSupported` |
| 31 | `@Async` method called inside a tx | none on `task-N` | no transaction | T | thread-bound transactions | `@Async @Transactional` for its own tx | – | `Exp16…transactionDoesNotFollow…` |
| 32 | `CompletableFuture.supplyAsync` inside a tx | none | no transaction | T | thread-bound | – | – | same |
| 33 | other thread reads uncommitted insert | separate | sees 0 rows | D | uncommitted data invisible | – | DB | `Exp16…otherThreadCannotSeeUncommittedInsert` |
| 34 | `@Async @Transactional` work, outer fails | separate | async work committed | T | separate transaction on another thread | events after commit / outbox | – | `Exp16…outerRollbackDoesNotUndoAsyncWork` |
| 35 | two TMs, none `@Primary` | – | `NoUniqueBeanDefinitionException` at first call | T | ambiguous manager | `@Primary` or qualifier | C | `Exp20AmbiguousManagersTest` |
| 36 | `@Transactional` (JPA TM) writing to a second DB | JPA only | second DB write survives rollback | T | TM controls one resource | right qualifier; outbox; JTA | TM, C | `Exp20…defaultManager…` |
| 37 | `@Transactional("reportingTM")` + JPA repository | reporting only | JPA write committed separately | T | repo made its own JPA tx | one TM per unit of work | TM, C | `Exp20…reportingManager…` |

## Rollback behaviour

| # | Scenario | Outcome | Kind | Why | Fix | Test |
|---|---|---|---|---|---|---|
| 38 | RuntimeException | rollback | R | default rule | – | `Exp07…runtimeException_rollsBack` |
| 39 | checked exception | **commit**, exception rethrown | R | default rule | `rollbackFor` | `Exp07…checkedException_commits` |
| 40 | checked + `rollbackFor` | rollback | R | rule | – | `Exp07…checkedExceptionWithRollbackFor…` |
| 41 | runtime + `noRollbackFor` | commit | R | rule | – | `Exp07…runtimeExceptionWithNoRollbackFor…` |
| 42 | `Error` | rollback | R | default rule | – | `Exp07…error_rollsBack` |
| 43 | exception after the tx call returned | committed already | T | boundary passed | widen the boundary / compensate | `Exp07…exceptionAfterTheTransactionCommitted…` |
| 44 | exception caught in the same method | commit | R | interceptor never saw it | rethrow, or `setRollbackOnly()` | `Exp08…catchingYourOwnException_commits` |
| 45 | caught exception from a joined tx bean | **`UnexpectedRollbackException`**, nothing saved | R | participant marked rollback-only | don't catch / REQUIRES_NEW / validate first | `Exp08…catchingExceptionFromJoinedTransactionalBean…` |
| 46 | caught exception from a non-tx bean | commit | R | no interceptor marked anything | – | `Exp08…catchingExceptionFromNonTransactionalBean…` |
| 47 | caught exception from a REQUIRES_NEW bean | outer commits, inner rolled back | R | separate transactions | – | `Exp08…catchingExceptionFromRequiresNew…` |
| 48 | `setRollbackOnly()` + normal return | silent rollback | R | owner marked it | – | `Exp08…setRollbackOnly…` |
| 49 | caught duplicate-key from repository | `UnexpectedRollbackException` | R/D | repository participant failed | check existence first / `INSERT IGNORE` / separate tx | `Exp08…catchingDuplicateKeyFromRepository…` |
| 50 | sync `@EventListener` throws | publisher rolled back | R | runs inside the publisher's transaction | – | `Exp17…exceptionInImmediateListener…` |

## JPA and database behaviour

| # | Scenario | Outcome | Kind | Why | Test |
|---|---|---|---|---|---|
| 51 | modify managed entity, no `save()` | persisted at commit | J | dirty checking | `Exp03…changeToManagedEntityIsSaved…` |
| 52 | after `flush()`, other connection reads | old value | J/D | flush ≠ commit | `Exp13…flushSendsSql…` |
| 53 | JPQL query after a change | auto-flush first | J | FlushMode AUTO | `Exp13…jpqlQueryTriggersAutoFlush` |
| 54 | SQL update behind Hibernate's back | entity stale until `refresh()` | J | first-level cache | `Exp13…sqlChangeBehindHibernatesBack…` |
| 55 | modify entity after the tx returned it | nothing persisted | J | detached | `Exp13…changingAnEntityAfterTheTransaction…` |
| 56 | dirty entity in `readOnly = true` | not persisted, no error | J | flush skipped | `Exp14…dirtyEntityInReadOnly…` |
| 57 | INSERT in `readOnly = true` | error: "Cannot execute statement in a READ ONLY transaction" | D | MariaDB read-only transaction | `Exp14…explicitInsertInReadOnly…` |
| 58 | read-only inner joins read-write outer | change persisted, inner sees readOnly=false | T/J | outer's flags win | `Exp14…readOnlyInnerJoiningReadWriteOuter…` |
| 59 | read-write inner joins read-only outer | **change lost**, inner sees readOnly=true | T/J | outer's flags win | `Exp14…readWriteInnerJoiningReadOnlyOuter…` |
| 60 | lazy association after tx (`open-in-view: false`) | `LazyInitializationException` | J | session closed | `Exp15…touchingLazyAssociation…` |
| 61 | id of a lazy proxy after tx | works | J | FK already loaded | `Exp15…idOfLazyProxy…` |
| 62 | REPEATABLE READ: re-read after other commit | same old value | D | consistent snapshot | `Exp18…repeatableRead…` |
| 63 | READ COMMITTED: re-read after other commit | new value | D | non-repeatable read | `Exp18…readCommitted…` |
| 64 | concurrent read-modify-write, no lock | **lost update** | D | both computed from the same old value | `Exp18…losesAnUpdate` |
| 65 | `SELECT … FOR UPDATE` | second waits, no loss | D | row lock | `Exp18…pessimisticLock…` |
| 66 | `@Version` entity, concurrent update | `ObjectOptimisticLockingFailureException` | J/D | version mismatch | `Exp18…optimisticLock…` |

## External systems and callbacks

| # | Scenario | Outcome | Kind | Fix | Test |
|---|---|---|---|---|---|
| 67 | external charge inside tx, tx rolls back | customer charged, no order | E | after-commit or outbox | `Exp19…callInsideTransaction…` |
| 68 | external call inside tx | DB connection held during the call | E | call outside the transaction | `Exp19…holdsADatabaseConnection…` |
| 69 | `afterCommit()` synchronization | call only after successful commit | OK | – | `Exp19…afterCommitCallback…` |
| 70 | outbox row + relay | nothing sent on rollback; sent once on success | OK | – | `Exp19…outbox…` |
| 71 | `AFTER_COMMIT` listener writes without new tx | **write lost** | T | use `REQUIRES_NEW` | `Exp17…afterCommit_onlyTheRequiresNewWriteIsSaved` |
| 72 | tx rolls back | `AFTER_COMMIT` skipped, `AFTER_ROLLBACK` runs | OK | – | `Exp17…rollback_afterCommitListenersNeverRun` |
| 73 | event published with no transaction | `@TransactionalEventListener`s skipped | T | `fallbackExecution = true` if wanted | `Exp17…publishedOutsideTransaction…` |
