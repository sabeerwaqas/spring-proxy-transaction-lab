package com.txlab.exp07_rollback_rules;

/** An UNCHECKED exception (extends RuntimeException). */
public class FraudSuspectedException extends RuntimeException {

    public FraudSuspectedException(String message) {
        super(message);
    }
}
