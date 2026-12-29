# Experiment 12: MANDATORY, SUPPORTS, NOT_SUPPORTED, NEVER

**Code:** `com.txlab.exp12_propagation_modes` · **Test:** `Exp12PropagationModesTest` · **Run:** `./mvnw test -Dtest=Exp12*`

## Predict
Each mode is called (a) from the test thread with no transaction, (b) from a `@Transactional` method of another bean.
Fill in: active? transaction name? exception?

<details><summary><b>Answers (verified)</b></summary>

| Mode | (a) no transaction | (b) inside a transaction |
|---|---|---|
| MANDATORY | `IllegalTransactionStateException` | joins (`PropagationCaller.mandatory`) |
| SUPPORTS | runs without; `synchronizationActive = true` | joins |
| NOT_SUPPORTED | runs without | caller's suspended; runs without |
| NEVER | runs without | `IllegalTransactionStateException` |
</details>

## When to use
MANDATORY: a method that must never be the start of a unit of work (e.g. "debit" helpers). NOT_SUPPORTED: slow
work you deliberately keep outside the transaction. SUPPORTS and NEVER are rarely needed.
