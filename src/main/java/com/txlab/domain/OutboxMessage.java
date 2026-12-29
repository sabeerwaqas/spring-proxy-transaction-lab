package com.txlab.domain;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Transactional outbox (experiment 19): "call the outside world later", saved in the same transaction as the data. */
@Entity
public class OutboxMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;

    private String payload;

    private Instant sentAt;

    protected OutboxMessage() {
    }

    public OutboxMessage(String type, String payload) {
        this.type = type;
        this.payload = payload;
    }

    public void markSent() {
        this.sentAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
