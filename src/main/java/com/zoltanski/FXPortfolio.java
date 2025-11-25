package com.zoltanski;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class FXPortfolio {
    private final String portfolioId;
    private final Map<String, CurrencyPosition> positions;
    private final String baseCurrency;

    public FXPortfolio(String portfolioId, String baseCurrency) {
        this.portfolioId = portfolioId;
        this.baseCurrency = baseCurrency;
        this.positions = new HashMap<>();
    }

    public void addTransaction(String currency, BigDecimal amount) {
        if (currency.equals(baseCurrency)) {
            throw new IllegalArgumentException(
                    "Cannot trade base currency: " + baseCurrency);
        }

        CurrencyPosition current = positions.getOrDefault(
                currency,
                new CurrencyPosition(currency, BigDecimal.ZERO));

        positions.put(currency, current.add(amount));
    }

    public CurrencyPosition getPosition(String currency) {
        return positions.getOrDefault(
                currency,
                new CurrencyPosition(currency, BigDecimal.ZERO));
    }

    public Set<String> getAllCurrencies() {
        return Collections.unmodifiableSet(positions.keySet());
    }

    public Map<String, CurrencyPosition> getAllPositions() {
        return Collections.unmodifiableMap(positions);
    }

    public BigDecimal getTotalExposure(String currency) {
        return getPosition(currency).getAbsoluteAmount();
    }

    public int getNumberOfActivePositions() {
        return (int) positions.values().stream()
                .filter(pos -> !pos.isFlat())
                .count();
    }

    public String getPortfolioId() {
        return portfolioId;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public void closePosition(String currency) {
        positions.remove(currency);
    }

    public void closeAllPositions() {
        positions.clear();
    }

    @Override
    public String toString() {
        return String.format("FXPortfolio{id='%s', base='%s', positions=%d}",
                portfolioId, baseCurrency, positions.size());
    }
}
