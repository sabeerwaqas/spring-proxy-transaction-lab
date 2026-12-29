package com.txlab.exp09_required;

import com.txlab.support.TxSnapshot;

/** What each of the three methods saw. Compare the transaction names. */
public record TransferResult(TxSnapshot transfer, TxSnapshot debit, TxSnapshot credit) {
}
