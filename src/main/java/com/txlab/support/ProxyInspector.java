package com.txlab.support;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.aop.support.AopUtils;

/**
 * Describes an object the way you would inspect it in a debugger: what is its real class, and is it a proxy?
 *
 * <p>AopUtils is a public, supported Spring API. It is fine for debugging and tests. Application code that
 * branches on "am I a proxy?" is a design smell, so keep this class to experiments and diagnostics.
 */
public final class ProxyInspector {

    private ProxyInspector() {
    }

    public static String describe(String label, Object object) {
        Class<?> runtimeClass = object.getClass();
        return """
                ---- %s ----
                  getClass()                : %s
                  AopUtils.isAopProxy       : %s
                  AopUtils.isJdkDynamicProxy: %s
                  AopUtils.isCglibProxy     : %s
                  AopUtils.getTargetClass   : %s
                  superclass                : %s
                  interfaces                : %s
                """.formatted(
                label,
                runtimeClass.getName(),
                AopUtils.isAopProxy(object),
                AopUtils.isJdkDynamicProxy(object),
                AopUtils.isCglibProxy(object),
                AopUtils.getTargetClass(object).getName(),
                runtimeClass.getSuperclass() == null ? "-" : runtimeClass.getSuperclass().getName(),
                Arrays.stream(runtimeClass.getInterfaces()).map(Class::getSimpleName)
                        .collect(Collectors.joining(", ")));
    }
}
