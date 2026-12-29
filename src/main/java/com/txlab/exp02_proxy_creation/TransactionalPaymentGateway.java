package com.txlab.exp02_proxy_creation;

import com.txlab.support.TxSnapshot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** @Transactional on the CLASS: applies to every public method. */
@Service
@Transactional
public class TransactionalPaymentGateway implements PaymentGateway {

    @Override
    public TxSnapshot charge(String reference) {
        return TxSnapshot.capture();
    }
}
