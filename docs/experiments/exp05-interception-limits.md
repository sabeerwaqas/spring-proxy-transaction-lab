# Experiment 05: What the proxy can and cannot intercept

**Code:** `com.txlab.exp05_interception_limits.LimitsService` · **Tests:** `Exp05InterceptionLimitsTest`,
`Exp05FinalClassTest` · **Run:** `./mvnw test -Dtest='Exp05*'`

## Predict
Called from another class (the test, same package), which of these run in a transaction?
`public`, `protected`, package-private, `final`, `final` using an injected field, `static`, `private` (via a public
method), the public method on `new LimitsService(...)`, the public method on the unwrapped target.
And: a `final` class with `@Transactional` under Boot's CGLIB default?

<details><summary><b>Answers (verified, Spring Framework 7.1, CGLIB)</b></summary>

| Method | Transaction? | Note |
|---|---|---|
| public | yes | |
| protected | **yes** | since Spring 6.0 for class-based proxies (earlier versions: no) |
| package-private | **yes** | same |
| final | no | CGLIB can't override it; runs on the proxy instance |
| final using a field | **NullPointerException** | the proxy instance was created without your constructor: its fields are null |
| static | no | no instance, no proxy |
| private | no | can't be overridden; only callable via `this` anyway |
| `new` object | no | not a Spring bean |
| unwrapped target | no | proxy skipped |

Final class: the context fails to start: `Could not generate CGLIB subclass of class ...FinalTransactionalWorker:
Common causes of this problem include using a final class or a non-visible class`. A `ProxyFactory` with
`proxyTargetClass=true` throws `AopConfigException`; with an interface it can still build a JDK proxy.
</details>

## Kotlin note
Kotlin classes and methods are final by default; the `kotlin-spring` (all-open) compiler plugin opens classes
annotated with Spring stereotypes and `@Transactional`. (General knowledge, not demonstrated in this Java lab.)
