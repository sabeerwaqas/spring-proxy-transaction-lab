package com.txlab.exp02_proxy_creation;

import static org.assertj.core.api.Assertions.assertThat;

import com.txlab.LabIntegrationTest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.aop.Advisor;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.AopTestUtils;
import org.springframework.transaction.interceptor.TransactionInterceptor;

/** Experiment 02: how proxies are built, what is inside them, and who creates them. */
class Exp02ProxyCreationTest extends LabIntegrationTest {

    @Autowired
    ApplicationContext context;

    @Autowired
    TransactionalPaymentGateway gatewayByClass;

    @Autowired
    PaymentGateway gatewayByInterface;

    // ---- Part 1: proxies by hand ----

    @Test
    void jdkProxyRunsExtraCodeAroundTheCall() {
        List<String> log = new ArrayList<>();
        Greeter proxy = HandWrittenProxies.jdkProxy(new PoliteGreeter(), log);

        assertThat(proxy.greet("Ann")).isEqualTo("Hello, Ann");
        assertThat(log).containsExactly("before greet", "after greet");
        // A JDK proxy implements the interface only. It is NOT a PoliteGreeter.
        assertThat(proxy).isInstanceOf(Greeter.class).isNotInstanceOf(PoliteGreeter.class);
    }

    @Test
    void callsInsideTheTargetNeverPassThroughTheProxy() {
        List<String> log = new ArrayList<>();
        Greeter proxy = HandWrittenProxies.jdkProxy(new PoliteGreeter(), log);

        proxy.greetTwice("Ann"); // inside, the target calls this.greet() twice

        assertThat(log).containsExactly("before greetTwice", "after greetTwice"); // no "before greet"
    }

    @Test
    void proxyFactoryPicksJdkOrCglib() {
        Object jdk = HandWrittenProxies.springProxy(new PoliteGreeter(), new ArrayList<>(), false);
        Object cglib = HandWrittenProxies.springProxy(new PoliteGreeter(), new ArrayList<>(), true);

        assertThat(AopUtils.isJdkDynamicProxy(jdk)).isTrue();
        assertThat(jdk).isNotInstanceOf(PoliteGreeter.class);
        assertThat(AopUtils.isCglibProxy(cglib)).isTrue();
        assertThat(cglib).isInstanceOf(PoliteGreeter.class); // subclass
    }

    // ---- Part 2: the proxies Spring builds for you ----

    @Test
    void springBootUsesCglibEvenWhenTheBeanHasAnInterface() {
        assertThat(AopUtils.isCglibProxy(gatewayByClass)).isTrue();
        assertThat(gatewayByInterface).isSameAs(gatewayByClass); // one bean, injectable by both types
    }

    @Test
    void theProxyCarriesTheTransactionAdvisor() {
        Advised advised = (Advised) gatewayByClass; // every Spring AOP proxy implements Advised
        List<Advisor> advisors = Arrays.asList(advised.getAdvisors());

        advisors.forEach(a -> System.out.println("advisor: " + a.getClass().getName() + " -> " + a.getAdvice()));
        assertThat(advised.isProxyTargetClass()).isTrue();
        assertThat(advisors).anySatisfy(a -> assertThat(a.getAdvice()).isInstanceOf(TransactionInterceptor.class));
    }

    @Test
    void behindTheProxyIsYourPlainObject() {
        Object target = AopTestUtils.getTargetObject(gatewayByClass);

        assertThat(target.getClass()).isEqualTo(TransactionalPaymentGateway.class);
        assertThat(AopUtils.isAopProxy(target)).isFalse();
        // Calling the target directly skips the interceptor: no transaction.
        assertThat(((TransactionalPaymentGateway) target).charge("r1").active()).isFalse();
        assertThat(gatewayByClass.charge("r1").active()).isTrue();
    }

    @Test
    void anAutoProxyCreatorBeanPostProcessorBuildsTheProxies() {
        Object creator = context.getBean("org.springframework.aop.config.internalAutoProxyCreator");
        System.out.println("auto proxy creator: " + creator.getClass().getName());
        // AspectJ-aware, because spring-boot-starter-data-jpa brings aspectjweaver (via spring-aspects).
        // Without aspectjweaver on the classpath, Boot would register InfrastructureAdvisorAutoProxyCreator.
        assertThat(creator.getClass().getSimpleName()).isEqualTo("AnnotationAwareAspectJAutoProxyCreator");
    }

    // ---- Part 3: your own aspect works the same way, and has the same limits ----

    @Autowired
    ReportService reports;

    @Autowired
    TracingAspect tracing;

    @Test
    void customAspectSeesCallsThroughTheProxy_butNotSelfInvocation() {
        tracing.calls().clear();
        reports.monthly();
        assertThat(tracing.calls()).containsExactly("ReportService.monthly");

        tracing.calls().clear();
        reports.monthlyAndDailyViaThis();
        assertThat(tracing.calls()).containsExactly("ReportService.monthlyAndDailyViaThis"); // no "daily"
    }
}
