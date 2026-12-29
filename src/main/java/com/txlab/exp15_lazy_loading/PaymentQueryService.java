package com.txlab.exp15_lazy_loading;

import com.txlab.domain.Payment;
import com.txlab.domain.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 15: Payment.account is LAZY. Hibernate puts a proxy there and loads the row on first access,
 * which needs an open session. With spring.jpa.open-in-view=false the session closes with the transaction.
 */
@Service
public class PaymentQueryService {

    private final PaymentRepository payments;

    public PaymentQueryService(PaymentRepository payments) {
        this.payments = payments;
    }

    /** Returns the entity; its account is still an uninitialised proxy. */
    @Transactional(readOnly = true)
    public Payment findEntity(Long id) {
        return payments.findById(id).orElseThrow();
    }

    /** Fix 1: map to a DTO while the transaction (and session) is still open. */
    @Transactional(readOnly = true)
    public PaymentView findView(Long id) {
        Payment p = payments.findById(id).orElseThrow();
        return new PaymentView(p.getReference(), p.getAmount(), p.getAccount().getOwner());
    }

    /** Fix 2: fetch the association in the same query (join fetch). */
    @Transactional(readOnly = true)
    public Payment findWithAccount(Long id) {
        return payments.findWithAccountById(id).orElseThrow();
    }
}
