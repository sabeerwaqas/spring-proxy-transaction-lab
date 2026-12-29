package com.txlab.exp16_async;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Turns on @Async. This adds ANOTHER proxy-producing post-processor (AsyncAnnotationBeanPostProcessor);
 * @Async beans get an interceptor that hands the call to Spring Boot's task executor ("task-N" threads).
 */
@Configuration
@EnableAsync
public class AsyncConfig {
}
