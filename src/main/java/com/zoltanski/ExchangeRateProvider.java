package com.zoltanski;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ExchangeRateProvider {
    private final String baseCurrency;
    private final Map<String, BigDecimal> ratesCache;
    private LocalDateTime lastUpdate;

    public ExchangeRateProvider(String baseCurrency) {
        this.baseCurrency = baseCurrency;
        this.ratesCache = new HashMap<>();
        this.lastUpdate = LocalDateTime.now();
        // Initialize with sample rates
        initializeSampleRates();
    }

    private void initializeSampleRates() {
        ratesCache.put("EUR", new BigDecimal("1.1050"));
        ratesCache.put("GBP", new BigDecimal("1.2750"));
        ratesCache.put("JPY", new BigDecimal("0.0069"));
        ratesCache.put("CHF", new BigDecimal("1.0920"));
        ratesCache.put("AUD", new BigDecimal("0.6530"));
        ratesCache.put("CAD", new BigDecimal("0.7350"));
    }

    public BigDecimal getRate(String targetCurrency) {
        return Optional.ofNullable(ratesCache.get(targetCurrency))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Rate not available for: " + targetCurrency));
    }

    public void updateRate(String currency, BigDecimal rate) {
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Exchange rate must be positive");
        }
        ratesCache.put(currency, rate);
        this.lastUpdate = LocalDateTime.now();
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public boolean isRateAvailable(String currency) {
        return ratesCache.containsKey(currency);
    }
}
