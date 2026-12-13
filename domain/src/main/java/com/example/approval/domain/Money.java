package com.example.approval.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/** Value object: a positive amount of money. BigDecimal, never double. */
public record Money(BigDecimal amount, Currency currency) {
    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
