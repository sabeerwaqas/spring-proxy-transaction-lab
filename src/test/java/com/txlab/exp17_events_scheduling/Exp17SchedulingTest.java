package com.txlab.exp17_events_scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import com.txlab.LabIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

/** Experiment 17: @Scheduled jobs (separate context with scheduling switched on). */
@TestPropertySource(properties = "lab.scheduling.enabled=true")
class Exp17SchedulingTest extends LabIntegrationTest {

    @Autowired
    InterestJob job;

    @Test
    void scheduledTransactionalMethodRunsInATransaction_selfInvokedOneDoesNot() throws InterruptedException {
        for (int i = 0; i < 50 && (job.transactionalRuns().isEmpty() || job.selfInvokedRuns().isEmpty()); i++) {
            Thread.sleep(100);
        }
        System.out.println("scheduled: " + job.transactionalRuns().get(0) + " / " + job.selfInvokedRuns().get(0));

        assertThat(job.transactionalRuns().get(0).active()).isTrue();
        assertThat(job.transactionalRuns().get(0).thread()).startsWith("scheduling-");
        assertThat(job.selfInvokedRuns().get(0).active()).isFalse();
    }
}
