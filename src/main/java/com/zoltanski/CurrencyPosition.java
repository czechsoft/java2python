package com.zoltanski;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class CurrencyPosition {
    private final String currency;
    private final BigDecimal amount;
    private final int decimalPlaces;

    public CurrencyPosition(String currency, BigDecimal amount) {
        this.currency = Objects.requireNonNull(currency, "Currency cannot be null");
        this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
        this.decimalPlaces = 2; // Standard FX decimal places
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getAmount() {
        return amount.setScale(decimalPlaces, RoundingMode.HALF_UP);
    }

    public boolean isLong() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isShort() {
        return amount.compareTo(BigDecimal.ZERO) < 0;
    }

    public boolean isFlat() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public CurrencyPosition add(BigDecimal addAmount) {
        return new CurrencyPosition(currency, amount.add(addAmount));
    }

    public BigDecimal getAbsoluteAmount() {
        return amount.abs();
    }

    @Override
    public String toString() {
        return String.format("%s: %s", currency, getAmount());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CurrencyPosition that = (CurrencyPosition) o;
        return currency.equals(that.currency) &&
                amount.compareTo(that.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(currency, amount);
    }
}
