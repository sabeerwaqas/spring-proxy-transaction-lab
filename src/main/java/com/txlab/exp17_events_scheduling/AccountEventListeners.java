package com.txlab.exp17_events_scheduling;

import com.txlab.domain.AuditLog;
import com.txlab.domain.AuditLogRepository;
import com.txlab.support.TxSnapshot;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Experiment 17: four listeners for the same event. Each writes a line to `log`. */
@Component
public class AccountEventListeners {

    private final AuditLogRepository audits;
    private final List<String> log = new CopyOnWriteArrayList<>();

    public AccountEventListeners(AuditLogRepository audits) {
        this.audits = audits;
    }

    /** Runs immediately, inside publishEvent(), on the publisher's thread and INSIDE its transaction. */
    @EventListener
    public void immediately(AccountOpenedEvent event) {
        log.add("immediately active=" + TxSnapshot.capture().active());
        if (event.owner().startsWith("reject")) {
            throw new IllegalStateException("listener rejected " + event.owner());
        }
    }

    /** Runs after the commit. Writes WITHOUT starting a new transaction. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void afterCommitPlainWrite(AccountOpenedEvent event) {
        log.add("afterCommit-plain");
        audits.save(new AuditLog("after-commit plain: " + event.owner()));
    }

    /** Runs after the commit, in its own new transaction. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void afterCommitNewTransaction(AccountOpenedEvent event) {
        log.add("afterCommit-requiresNew");
        audits.save(new AuditLog("after-commit requires-new: " + event.owner()));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    public void afterRollback(AccountOpenedEvent event) {
        log.add("afterRollback");
    }

    public List<String> log() {
        return log;
    }
}
