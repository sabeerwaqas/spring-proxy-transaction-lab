package com.txlab.support;

import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * A photo of the transaction state of the CURRENT THREAD at the moment {@link #capture()} is called.
 *
 * <p>TransactionSynchronizationManager is public Spring API and safe to call for diagnostics. It reads
 * thread-local state, which is exactly why transactions do not follow you into other threads (experiment 16).
 *
 * @param active                 a real transaction is running (isActualTransactionActive)
 * @param name                   the transaction's name: by default the fully qualified method that STARTED it
 * @param readOnly               the read-only flag of the transaction that owns the synchronization
 * @param synchronizationActive  Spring is collecting callbacks for this thread (can be true with no real transaction)
 * @param thread                 the thread that captured the snapshot
 */
public record TxSnapshot(boolean active, String name, boolean readOnly, boolean synchronizationActive, String thread) {

    public static TxSnapshot capture() {
        return new TxSnapshot(
                TransactionSynchronizationManager.isActualTransactionActive(),
                TransactionSynchronizationManager.getCurrentTransactionName(),
                TransactionSynchronizationManager.isCurrentTransactionReadOnly(),
                TransactionSynchronizationManager.isSynchronizationActive(),
                Thread.currentThread().getName());
    }

    /** The method name part of the transaction name, e.g. "TransferService.transfer". */
    public String shortName() {
        if (name == null) {
            return null;
        }
        String[] parts = name.split("\\.");
        return parts.length < 2 ? name : parts[parts.length - 2] + "." + parts[parts.length - 1];
    }
}
