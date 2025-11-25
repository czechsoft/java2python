package com.zoltanski;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class RiskAnalyzer {
    private final FXPortfolio portfolio;
    private final ExchangeRateProvider rateProvider;
    private static final BigDecimal VAR_CONFIDENCE_95 = new BigDecimal("1.645");
    private static final BigDecimal VAR_CONFIDENCE_99 = new BigDecimal("2.326");

    public RiskAnalyzer(FXPortfolio portfolio, ExchangeRateProvider rateProvider) {
        this.portfolio = portfolio;
        this.rateProvider = rateProvider;
    }

    public BigDecimal calculateRiskOn10PercentMove(String currency) {
        CurrencyPosition position = portfolio.getPosition(currency);
        BigDecimal riskFactor = new BigDecimal("0.10");
        return position.getAbsoluteAmount()
                .multiply(riskFactor)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculatePortfolioValueInBase() {
        BigDecimal totalValue = BigDecimal.ZERO;

        for (String currency : portfolio.getAllCurrencies()) {
            CurrencyPosition position = portfolio.getPosition(currency);
            BigDecimal rate = rateProvider.getRate(currency);
            BigDecimal currencyValue = position.getAmount().multiply(rate);
            totalValue = totalValue.add(currencyValue);
        }

        return totalValue.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateVAR95Percent() {
        // Simplified VAR calculation: assumes 5% daily volatility across all positions
        BigDecimal volatility = new BigDecimal("0.05");
        BigDecimal portfolioValue = calculatePortfolioValueInBase();
        return portfolioValue
                .multiply(VAR_CONFIDENCE_95)
                .multiply(volatility)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateVAR99Percent() {
        // Simplified VAR calculation: assumes 5% daily volatility across all positions
        BigDecimal volatility = new BigDecimal("0.05");
        BigDecimal portfolioValue = calculatePortfolioValueInBase();
        return portfolioValue
                .multiply(VAR_CONFIDENCE_99)
                .multiply(volatility)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Map<String, BigDecimal> calculateRiskByPosition() {
        Map<String, BigDecimal> riskMap = new HashMap<>();

        for (String currency : portfolio.getAllCurrencies()) {
            BigDecimal risk = calculateRiskOn10PercentMove(currency);
            riskMap.put(currency, risk);
        }

        return riskMap;
    }

    public boolean isHighRisk(BigDecimal threshold) {
        BigDecimal totalRisk = calculateRiskByPosition().values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalRisk.compareTo(threshold) > 0;
    }

    public Map<String, String> generateRiskSummary() {
        Map<String, String> summary = new HashMap<>();
        summary.put("Portfolio Value (Base)", calculatePortfolioValueInBase().toString());
        summary.put("VaR 95%", calculateVAR95Percent().toString());
        summary.put("VaR 99%", calculateVAR99Percent().toString());
        summary.put("Active Positions", String.valueOf(portfolio.getNumberOfActivePositions()));
        return summary;
    }
}
