# Experiment 02: How proxies are built

**Code:** `com.txlab.exp02_proxy_creation` · **Tests:** `Exp02ProxyCreationTest`, `Exp02JdkProxyConfigTest`
· **Run:** `./mvnw test -Dtest='Exp02*'`

## Part 1: proxies by hand
Read `HandWrittenProxies.jdkProxy`. It is a complete proxy in ten lines: an `InvocationHandler` that logs, then
forwards with `method.invoke(target, args)`. `PoliteGreeter.greetTwice` calls `greet` twice on `this`.

**Predict:** after `proxy.greetTwice("Ann")`, what does the log contain? Is the JDK proxy an instance of
`PoliteGreeter`? What does `ProxyFactory` produce with `proxyTargetClass` false vs true?

## Part 2: Spring's proxies
`TransactionalPaymentGateway` implements `PaymentGateway` and is `@Transactional`.
**Predict:** JDK or CGLIB? What advisors does it hold? What's behind it? What happens when you call the target
directly? Which bean creates proxies?

## Part 3: your own aspect
`TracingAspect` records every `@Traced` method call. `ReportService.monthlyAndDailyViaThis()` calls `monthly()`
and `daily()` on `this`. **Predict** the recorded calls.

## Part 4: `spring.aop.proxy-target-class=false`
**Predict:** proxy type of `PaymentGateway` and of `AccountOpeningService` (no interface); can you still
`getBean(TransactionalPaymentGateway.class)`?

## Inspect
- Breakpoint in `TracingAspect.trace`, call `reports.monthly()`: the frames show the CGLIB proxy → `ReflectiveMethodInvocation.proceed` → your aspect.
- The test `theProxyCarriesTheTransactionAdvisor` prints the advisors.

<details><summary><b>Answers (verified)</b></summary>

- Hand proxy: log is `[before greetTwice, after greetTwice]`. The inner `greet` calls are invisible to the
  proxy. The JDK proxy is a `Greeter` but **not** a `PoliteGreeter`. `ProxyFactory`: false + interface → JDK; true → CGLIB subclass.
- Spring Boot gives `TransactionalPaymentGateway` a **CGLIB** proxy despite the interface; the same object is
  injectable as `PaymentGateway` and as `TransactionalPaymentGateway`.
- Advisors: `BeanFactoryTransactionAttributeSourceAdvisor → TransactionInterceptor`; `isProxyTargetClass() == true`.
- `AopTestUtils.getTargetObject(...)` is a plain `TransactionalPaymentGateway`; calling it directly → no transaction.
- The proxy creator is `AnnotationAwareAspectJAutoProxyCreator`, because `spring-boot-starter-data-jpa` brings
  `aspectjweaver` (via `spring-aspects`). Without AspectJ on the classpath, Boot uses
  `InfrastructureAdvisorAutoProxyCreator`. This is a correction found by this very test: the first version
  asserted the other class and failed.
- Custom aspect: `[ReportService.monthly]`, and for the via-this call only `[ReportService.monthlyAndDailyViaThis]`.
- `proxy-target-class=false`: `PaymentGateway` → JDK proxy (still transactional); `getBean(TransactionalPaymentGateway.class)`
  → `BeansException`; `AccountOpeningService` → still CGLIB (no interface to use).
</details>
