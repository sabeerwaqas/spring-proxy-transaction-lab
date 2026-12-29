package com.txlab.exp15_lazy_loading;

import java.math.BigDecimal;

/** A DTO: plain data, no Hibernate proxies inside, safe to use anywhere. */
public record PaymentView(String reference, BigDecimal amount, String accountOwner) {
}
