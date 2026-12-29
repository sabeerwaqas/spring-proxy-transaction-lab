package com.txlab.exp19_external_calls;

import com.txlab.domain.InventoryItem;
import com.txlab.domain.InventoryItemRepository;
import com.txlab.domain.OutboxMessage;
import com.txlab.domain.OutboxMessageRepository;
import com.txlab.domain.PurchaseOrder;
import com.txlab.domain.PurchaseOrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Experiment 19: checkout = save order + charge the card + reserve stock. Reserving stock can fail
 * (out of stock) AFTER the card was charged. Three versions.
 */
@Service
public class CheckoutService {

    private final PurchaseOrderRepository orders;
    private final InventoryItemRepository inventory;
    private final OutboxMessageRepository outbox;
    private final ExternalPaymentClient payments;

    public CheckoutService(PurchaseOrderRepository orders, InventoryItemRepository inventory,
            OutboxMessageRepository outbox, ExternalPaymentClient payments) {
        this.orders = orders;
        this.inventory = inventory;
        this.outbox = outbox;
        this.payments = payments;
    }

    /** The bug: the external call happens inside the transaction. */
    @Transactional
    public void checkoutCallingProviderInsideTransaction(String sku, int quantity) {
        PurchaseOrder order = orders.save(new PurchaseOrder(sku, quantity, "PAID"));
        payments.charge("order-" + order.getId());
        reserve(sku, quantity);
    }

    /** Better: register the call to run only AFTER a successful commit. */
    @Transactional
    public void checkoutChargingAfterCommit(String sku, int quantity) {
        PurchaseOrder order = orders.save(new PurchaseOrder(sku, quantity, "PAID"));
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                payments.charge("order-" + order.getId());
            }
        });
        reserve(sku, quantity);
    }

    /** Most robust: write the intent to an outbox table in the SAME transaction; a relay sends it later. */
    @Transactional
    public void checkoutWithOutbox(String sku, int quantity) {
        PurchaseOrder order = orders.save(new PurchaseOrder(sku, quantity, "PAID"));
        outbox.save(new OutboxMessage("CHARGE", "order-" + order.getId()));
        reserve(sku, quantity);
    }

    private void reserve(String sku, int quantity) {
        InventoryItem item = inventory.findBySku(sku).orElseThrow();
        item.reserve(quantity);
    }
}
