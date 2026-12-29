package com.txlab.exp17_events_scheduling;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Scheduling is OFF unless lab.scheduling.enabled=true, so jobs don't run during other experiments. */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "lab.scheduling.enabled", havingValue = "true")
public class SchedulingConfig {
}
