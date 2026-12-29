package com.txlab.exp17_events_scheduling;

import com.txlab.support.TxSnapshot;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 17: scheduled jobs. The scheduler invokes the method on the bean from the context (the proxy),
 * so a @Transactional @Scheduled method IS transactional. Self-invocation inside the job is still self-invocation.
 */
@Component
@ConditionalOnProperty(name = "lab.scheduling.enabled", havingValue = "true")
public class InterestJob {

    private final List<TxSnapshot> transactionalRuns = new CopyOnWriteArrayList<>();
    private final List<TxSnapshot> selfInvokedRuns = new CopyOnWriteArrayList<>();

    @Scheduled(fixedDelay = 200)
    @Transactional
    public void transactionalJob() {
        transactionalRuns.add(TxSnapshot.capture());
    }

    @Scheduled(fixedDelay = 200)
    public void jobCallingOwnTransactionalMethod() {
        selfInvokedRuns.add(this.applyInterest());
    }

    @Transactional
    public TxSnapshot applyInterest() {
        return TxSnapshot.capture();
    }

    public List<TxSnapshot> transactionalRuns() {
        return transactionalRuns;
    }

    public List<TxSnapshot> selfInvokedRuns() {
        return selfInvokedRuns;
    }
}
