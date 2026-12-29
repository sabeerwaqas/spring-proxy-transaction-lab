package com.txlab.exp02_proxy_creation;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * A custom aspect. Spring turns it into an advisor and applies it with the SAME proxy mechanism as
 * @Transactional, so it has the same blind spots (self-invocation, final, private, ...).
 */
@Aspect
@Component
public class TracingAspect {

    private final List<String> calls = new CopyOnWriteArrayList<>();

    @Around("@annotation(com.txlab.exp02_proxy_creation.Traced)")
    public Object trace(ProceedingJoinPoint joinPoint) throws Throwable {
        calls.add(joinPoint.getSignature().getDeclaringType().getSimpleName() + "." + joinPoint.getSignature().getName());
        return joinPoint.proceed(); // like invocation.proceed(): continue to the next advice, then the target
    }

    public List<String> calls() {
        return calls;
    }
}
