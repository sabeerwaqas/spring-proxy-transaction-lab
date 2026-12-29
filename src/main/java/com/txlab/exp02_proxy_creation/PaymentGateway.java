package com.txlab.exp02_proxy_creation;

import com.txlab.support.TxSnapshot;

/** Experiment 02: a Spring bean that implements an interface. Does that make Spring choose a JDK proxy? */
public interface PaymentGateway {

    TxSnapshot charge(String reference);
}
