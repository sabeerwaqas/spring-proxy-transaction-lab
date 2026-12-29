package com.txlab.exp10_requires_new;

import com.txlab.domain.AuditLog;
import com.txlab.domain.AuditLogRepository;
import com.txlab.domain.PurchaseOrderRepository;
import com.txlab.support.TxSnapshot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 10: REQUIRES_NEW suspends the caller's transaction and runs in a brand-new one, on a
 * SECOND database connection. It commits (or rolls back) on its own, before the caller continues.
 */
@Service
public class AuditService {

    private final AuditLogRepository audits;
    private final PurchaseOrderRepository orders;

    public AuditService(AuditLogRepository audits, PurchaseOrderRepository orders) {
        this.audits = audits;
        this.orders = orders;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public TxSnapshot record(String message) {
        audits.save(new AuditLog(message));
        return TxSnapshot.capture();
    }

    /** Counts orders from inside a new transaction: can it see the caller's uncommitted order? */
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public long countOrdersInNewTransaction() {
        return orders.count();
    }
}
