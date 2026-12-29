package com.txlab.exp11_nested;

import com.txlab.domain.AuditLog;
import com.txlab.domain.AuditLogRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 11: NESTED with the application's JpaTransactionManager. */
@Service
public class NestedJpaService {

    private final AuditLogRepository audits;
    private final NestedJpaStep step;

    public NestedJpaService(AuditLogRepository audits, NestedJpaStep step) {
        this.audits = audits;
        this.step = step;
    }

    @Transactional
    public void outerCallsNested() {
        audits.save(new AuditLog("outer"));
        step.nestedStep();
    }

    @Service
    public static class NestedJpaStep {

        private final AuditLogRepository audits;

        public NestedJpaStep(AuditLogRepository audits) {
            this.audits = audits;
        }

        @Transactional(propagation = Propagation.NESTED)
        public void nestedStep() {
            audits.save(new AuditLog("nested"));
        }
    }
}
