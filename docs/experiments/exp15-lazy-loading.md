# Experiment 15: Lazy loading outside the transaction

**Code:** `com.txlab.exp15_lazy_loading` · **Test:** `Exp15LazyLoadingTest` · **Run:** `./mvnw test -Dtest=Exp15*`

`Payment.account` is `@ManyToOne(fetch = LAZY)`; `spring.jpa.open-in-view=false` (as in the WowBuddies backend).

## Predict
After `findEntity(id)` returns: `payment.getAccount().getOwner()`? `payment.getAccount().getId()`?
What do `findView` (DTO mapped inside the transaction) and `findWithAccount` (join fetch) give?

<details><summary><b>Answers (verified)</b></summary>

- `getOwner()` → `org.hibernate.LazyInitializationException`.
- `getId()` → works: the id is the foreign key already loaded with the payment; the proxy doesn't need the DB.
- `findView` and `findWithAccount` → `"alice"`.
</details>

## Fixes, in order of preference
Map to DTOs inside the service transaction; fetch what you need (`join fetch`, `@EntityGraph`); don't turn on
`open-in-view` to hide the problem (it keeps a connection-capable session open for the whole web request).
