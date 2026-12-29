package com.txlab.exp14_read_only;

import com.txlab.support.TxSnapshot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 14: mixing read-only and read-write through REQUIRED (joining). */
@Service
public class ReadOnlyCaller {

    private final ReadOnlyService inner;

    public ReadOnlyCaller(ReadOnlyService inner) {
        this.inner = inner;
    }

    @Transactional
    public TxSnapshot readWriteOuterCallsReadOnlyInner(Long id) {
        return inner.depositInReadOnly(id);
    }

    @Transactional(readOnly = true)
    public TxSnapshot readOnlyOuterCallsReadWriteInner(Long id) {
        return inner.depositReadWrite(id);
    }
}
