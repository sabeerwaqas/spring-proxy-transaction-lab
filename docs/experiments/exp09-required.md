# Experiment 09: REQUIRED across beans (bank transfer)

**Code:** `com.txlab.exp09_required` · **Tests:** `Exp09RequiredTest`, `Exp09TransferControllerTest`
· **Run:** `./mvnw test -Dtest='Exp09*'`

## Scenario
`TransferService.transfer` (`@Transactional`) calls `AccountDebitService.debit` and `AccountCreditService.credit`
(both `@Transactional`, default REQUIRED, separate beans). `transferWithoutTransaction` is identical minus the
annotation. `TransferController` exposes `POST /api/transfers?from=&to=&amount=`.

## Predict
1. Which transaction name do debit and credit report during `transfer`?
2. Alice 100 → transfer 30 to a non-existent account. Alice's balance afterwards, with and without the outer annotation?
3. Over HTTP, where does the transaction start: controller or service?

## Inspect
Log for `transfer`: one `Creating new transaction with name [...TransferService.transfer]`, then two
`Participating in existing transaction`, one commit. For `transferWithoutTransaction`: separate
`Creating new transaction` lines for `debit` and `credit`.

**Manual run:** `./mvnw spring-boot:run`, insert two accounts in database `txlab`, then
`curl -X POST "http://localhost:8090/api/transfers?from=1&to=2&amount=10"` (use your ids). The JSON shows all
three snapshots; put a breakpoint in `AccountCreditService.credit` and read the Frames view from the Tomcat
thread up through `TransferController` and both proxies.

<details><summary><b>Answers (verified)</b></summary>

1. Both report `TransferService.transfer`: they **joined**.
2. With the annotation: **100** (debit rolled back with the failed credit). Without: **70**. The debit
   committed in its own transaction; the money is gone.
3. At the `TransferService` proxy; the controller has no transaction. Thread `http-nio-…-exec-N`.
</details>
