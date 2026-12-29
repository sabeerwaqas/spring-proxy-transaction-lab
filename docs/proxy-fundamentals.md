# Proxy fundamentals

## What a proxy is

A **proxy** is an object that stands in front of another object (the **target**), has the same methods, and
gets every call first. It can run code before and after, then forwards the call to the target.

```
your code ──calls──► PROXY ──forwards──► TARGET (the object you wrote)
                       │
                       └─ before: begin transaction / after: commit or roll back
```

Why Spring uses proxies: you write `@Transactional` once instead of putting begin/commit/rollback code in every
method. The proxy adds that behaviour **from the outside**, without changing your class.

The key consequence, and the root of most transaction bugs:

> **Only calls that go THROUGH the proxy get the extra behaviour.** Code inside the target calling `this.x()`
> never leaves the target, so the proxy never sees it.

## Proxy vs target

| | Proxy | Target |
|---|---|---|
| Who creates it | Spring, after your bean is initialised | Spring, via your constructor |
| Class | `YourService$$SpringCGLIB$$0` or `jdk.proxy2.$Proxy123` | `YourService` |
| What you get from `@Autowired` | **this one** (if the bean is advised) | never, unless the bean is not advised |
| Has your injected fields | CGLIB: no (they are null; Spring creates it without running your constructor) | yes |
| Runs advice (`@Transactional`, `@Async`, aspects) | yes | no |

Verified in experiments 01, 02 and 05 (`finalMethod_runsOnTheProxyInstanceWhoseFieldsAreNull`).

## JDK dynamic proxy vs CGLIB proxy

| | JDK dynamic proxy | CGLIB proxy |
|---|---|---|
| Built with | `java.lang.reflect.Proxy` | bytecode generation: a **subclass** of your class |
| Requires | at least one interface | a non-final class |
| Is an instance of | the interfaces only | your class (and its interfaces) |
| Can intercept | interface methods | every overridable method: public, protected, package-private (Spring 6+), **not** final/private/static |
| Typical in Spring Boot | Spring Data repositories (`AccountRepository`) | your `@Service` classes, because Boot sets `spring.aop.proxy-target-class=true` |

Spring Boot defaults to CGLIB **even for beans that implement interfaces** (experiment 02). With
`spring.aop.proxy-target-class=false`, beans with interfaces get JDK proxies and can no longer be injected by
their concrete class; beans without interfaces still get CGLIB (experiment 02, `Exp02JdkProxyConfigTest`).

## How Spring creates the proxy

1. Spring creates your object (constructor, dependency injection).
2. Spring runs init callbacks (`@PostConstruct`) **on the target**, so no proxy exists yet (experiment 06).
3. A `BeanPostProcessor` called the **auto-proxy creator** checks all *advisors* (transaction advisor, your
   `@Aspect`s, ...) against the bean's methods. If any matches, it wraps the bean in a proxy holding the matching
   advisors.
4. The **proxy** is what gets registered in the context and injected everywhere.

In this lab (and in any Spring Boot app with `spring-boot-starter-data-jpa`, which brings `aspectjweaver`
through `spring-aspects`), the auto-proxy creator is `AnnotationAwareAspectJAutoProxyCreator`. The transaction
advisor is `BeanFactoryTransactionAttributeSourceAdvisor`, and its advice is `TransactionInterceptor`
(experiment 02).

Spring Data repositories are different: their proxies are built by Spring Data's repository factory, as JDK proxies
over `SimpleJpaRepository`, whose methods are already `@Transactional` (experiment 01 C, experiment 03).

## Injected bean vs `new`

`new MyService(...)` gives you a plain object: no proxy, no `@Transactional`, no `@Async`, no aspects.
Spring only adds behaviour to objects it creates and registers (experiments 01 D, 05).

## Every way to bypass the proxy (all verified)

| Bypass | Experiment |
|---|---|
| `this.method()` / calling a method of the same class | 04, 02 (custom aspect), 06, 17 (scheduled) |
| `private` method | 05 |
| `final` method (CGLIB) | 05 |
| `static` method | 05 |
| object created with `new` | 01, 05 |
| calling the target object obtained via `AopTestUtils`/unwrapping | 02, 05 |
| `@PostConstruct` method's own annotations (the proxy does not exist yet) | 06 |
