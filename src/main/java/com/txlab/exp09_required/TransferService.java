package com.txlab.exp09_required;

import com.txlab.support.TxSnapshot;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Experiment 09: a bank transfer made of two transactional steps in two other beans. */
@Service
public class TransferService {

    private final AccountDebitService debits;
    private final AccountCreditService credits;

    public TransferService(AccountDebitService debits, AccountCreditService credits) {
        this.debits = debits;
        this.credits = credits;
    }

    /** One transaction: debit and credit JOIN it. All or nothing. */
    @Transactional
    public TransferResult transfer(Long fromId, Long toId, BigDecimal amount) {
        TxSnapshot outer = TxSnapshot.capture();
        TxSnapshot debit = debits.debit(fromId, amount);
        TxSnapshot credit = credits.credit(toId, amount);
        return new TransferResult(outer, debit, credit);
    }

    /** The bug: no outer transaction, so debit and credit each commit on their own. */
    public TransferResult transferWithoutTransaction(Long fromId, Long toId, BigDecimal amount) {
        TxSnapshot outer = TxSnapshot.capture();
        TxSnapshot debit = debits.debit(fromId, amount);
        TxSnapshot credit = credits.credit(toId, amount);
        return new TransferResult(outer, debit, credit);
    }
}
