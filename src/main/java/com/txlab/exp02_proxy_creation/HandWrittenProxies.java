package com.txlab.exp02_proxy_creation;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.List;

import org.aopalliance.intercept.MethodInterceptor;
import org.springframework.aop.framework.ProxyFactory;

/**
 * Proxies built by hand, so there is no magic left. Spring's transaction proxy is the same idea with a
 * TransactionInterceptor in place of the "log" lines below.
 */
public final class HandWrittenProxies {

    private HandWrittenProxies() {
    }

    /** Plain JDK: java.lang.reflect.Proxy implements the INTERFACE and routes every call to an InvocationHandler. */
    public static Greeter jdkProxy(Greeter target, List<String> log) {
        InvocationHandler handler = (proxy, method, args) -> {
            log.add("before " + method.getName());
            try {
                return method.invoke(target, args);    // forward to the real object
            } catch (InvocationTargetException e) {
                throw e.getCause();                     // rethrow what the target threw
            } finally {
                log.add("after " + method.getName());
            }
        };
        return (Greeter) Proxy.newProxyInstance(Greeter.class.getClassLoader(), new Class<?>[] {Greeter.class}, handler);
    }

    /**
     * Spring's ProxyFactory: the API Spring itself uses. proxyTargetClass=false and the target has interfaces:
     * JDK proxy. proxyTargetClass=true: CGLIB subclass of the target's class.
     */
    public static Object springProxy(Object target, List<String> log, boolean proxyTargetClass) {
        ProxyFactory factory = new ProxyFactory(target);
        factory.setProxyTargetClass(proxyTargetClass);
        factory.addAdvice((MethodInterceptor) invocation -> {
            log.add("before " + invocation.getMethod().getName());
            try {
                return invocation.proceed();
            } finally {
                log.add("after " + invocation.getMethod().getName());
            }
        });
        return factory.getProxy();
    }
}
