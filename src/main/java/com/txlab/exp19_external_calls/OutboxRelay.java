package com.txlab.exp19_external_calls;

import com.txlab.domain.OutboxMessage;
import com.txlab.domain.OutboxMessageRepository;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Experiment 19: sends pending outbox messages. In production this runs on a schedule. If it crashes after
 * charging but before committing `sent_at`, the message is sent again next time: at-least-once delivery,
 * so the receiver must be idempotent (e.g. use the order id as an idempotency key).
 */
@Component
public class OutboxRelay {

    private final OutboxMessageRepository outbox;
    private final ExternalPaymentClient payments;

    public OutboxRelay(OutboxMessageRepository outbox, ExternalPaymentClient payments) {
        this.outbox = outbox;
        this.payments = payments;
    }

    @Transactional
    public int relayPending() {
        int sent = 0;
        for (OutboxMessage message : outbox.findBySentAtIsNullOrderByIdAsc()) {
            payments.charge(message.getPayload());
            message.markSent();
            sent++;
        }
        return sent;
    }
}
