package com.txlab.exp02_proxy_creation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.txlab.LabIntegrationTest;
import com.txlab.exp01_proxy_basics.AccountOpeningService;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;

/**
 * Experiment 02, part 3: the same application with spring.aop.proxy-target-class=false
 * (Spring Boot's default is true). This starts a second, separate Spring context.
 */
@TestPropertySource(properties = "spring.aop.proxy-target-class=false")
class Exp02JdkProxyConfigTest extends LabIntegrationTest {

    @Autowired
    ApplicationContext context;

    @Autowired
    PaymentGateway gateway;

    @Autowired
    AccountOpeningService serviceWithoutInterface;

    @Test
    void beanWithInterfaceBecomesJdkProxy() {
        assertThat(AopUtils.isJdkDynamicProxy(gateway)).isTrue();
        assertThat(gateway.charge("r1").active()).isTrue(); // still transactional
    }

    @Test
    void jdkProxyCannotBeInjectedByItsClass() {
        assertThatThrownBy(() -> context.getBean(TransactionalPaymentGateway.class))
                .isInstanceOf(BeansException.class);
    }

    @Test
    void beanWithoutInterfaceStillGetsCglib() {
        assertThat(AopUtils.isCglibProxy(serviceWithoutInterface)).isTrue();
    }
}
