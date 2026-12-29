package com.txlab.exp10_requires_new;

import com.txlab.domain.PurchaseOrder;
import com.txlab.domain.PurchaseOrderRepository;
import com.txlab.support.TxSnapshot;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 10: placing orders, with an audit trail that must survive failures. */
@Service
public class OrderPlacementService {

    private final PurchaseOrderRepository orders;
    private final AuditService audit;

    public OrderPlacementService(PurchaseOrderRepository orders, AuditService audit) {
        this.orders = orders;
        this.audit = audit;
    }

    /** Returns [before audit, inside audit, after audit]. */
    @Transactional
    public List<TxSnapshot> placeOrder(String sku, int quantity) {
        orders.save(new PurchaseOrder(sku, quantity, "NEW"));
        TxSnapshot before = TxSnapshot.capture();
        TxSnapshot inside = audit.record("order placed: " + sku);
        TxSnapshot after = TxSnapshot.capture();
        return List.of(before, inside, after);
    }

    @Transactional
    public void placeOrderThenFail(String sku, int quantity) {
        orders.save(new PurchaseOrder(sku, quantity, "NEW"));
        audit.record("order attempted: " + sku);
        throw new IllegalStateException("payment failed");
    }

    /** Returns [count seen by this transaction, count seen by a REQUIRES_NEW transaction]. */
    @Transactional
    public long[] orderCountsFromBothTransactions(String sku) {
        orders.save(new PurchaseOrder(sku, 1, "NEW")); // INSERT already sent (IDENTITY id), not committed
        return new long[] {orders.count(), audit.countOrdersInNewTransaction()};
    }
}
