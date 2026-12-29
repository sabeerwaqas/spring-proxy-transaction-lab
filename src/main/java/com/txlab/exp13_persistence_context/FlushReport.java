package com.txlab.exp13_persistence_context;

import java.math.BigDecimal;

/** Balances read with plain SQL at different moments inside ONE transaction. */
public record FlushReport(BigDecimal entityInMemory, BigDecimal sameConnectionBeforeFlush,
        BigDecimal sameConnectionAfterFlush, BigDecimal otherConnectionAfterFlush) {
}
