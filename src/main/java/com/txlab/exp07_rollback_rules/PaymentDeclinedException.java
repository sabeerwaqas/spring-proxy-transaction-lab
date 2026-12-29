package com.txlab.exp07_rollback_rules;

/** A CHECKED exception (extends Exception): a "business outcome" the caller is forced to handle. */
public class PaymentDeclinedException extends Exception {

    public PaymentDeclinedException(String message) {
        super(message);
    }
}
