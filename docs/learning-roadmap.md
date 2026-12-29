# Learning roadmap

**Rule:** move on only when you can predict the outcome of the next scenario on code you have not seen before.
Reciting a definition doesn't count. For each experiment: read the worksheet, write down your predictions, run
the test, read the log, then open the answers.

| Stage | Experiments | You have mastered it when you can... |
|---|---|---|
| 1. Proxies | 01, 02 | say, for any bean, whether it is proxied, which kind, and why; build a proxy by hand |
| 2. The transactional call | 03 | describe step by step what happens between the caller and your method, and when SQL is sent |
| 3. When interception does not happen | 04, 05, 06 | spot every call that bypasses the proxy in a class you have never seen |
| 4. Rollback rules | 07, 08 | predict commit/rollback for any combination of exception type, catch block and bean boundary |
| 5. Propagation | 09, 10, 11, 12 | name the transaction each method runs in, for a chain of calls across beans |
| 6. JPA inside transactions | 13, 14, 15 | explain when an entity change reaches the database, and when it silently doesn't |
| 7. Threads and callbacks | 16, 17 | say which thread and which transaction a piece of code runs in |
| 8. Production concerns | 18, 19, 20 | design a flow that stays correct with concurrency, external systems and two databases |

Suggested pace: one stage per session. Revisit with [revision-checklist.md](revision-checklist.md) after a week,
then after a month.

## Final check: independence

Take any service in a real project and, without running it, write down for one request:
1. every bean boundary the call crosses, and whether each is a proxy;
2. where each transaction starts, joins, is suspended, commits;
3. which exceptions roll back and which don't;
4. which entity changes reach the database and when.

Then verify it with the loggers and breakpoints from [debugging-guide.md](debugging-guide.md).
