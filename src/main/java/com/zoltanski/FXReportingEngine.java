package com.zoltanski;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class FXReportingEngine {
    private final FXPortfolio portfolio;
    private final RiskAnalyzer riskAnalyzer;
    private final ExchangeRateProvider rateProvider;

    public FXReportingEngine(FXPortfolio portfolio, RiskAnalyzer riskAnalyzer,
                             ExchangeRateProvider rateProvider) {
        this.portfolio = portfolio;
        this.riskAnalyzer = riskAnalyzer;
        this.rateProvider = rateProvider;
    }

    public String generateFullReport() {
        StringBuilder report = new StringBuilder();
        report.append("==========================================\n");
        report.append("FX PORTFOLIO REPORT\n");
        report.append("==========================================\n");
        report.append(String.format("Portfolio ID: %s\n", portfolio.getPortfolioId()));
        report.append(String.format("Base Currency: %s\n", portfolio.getBaseCurrency()));
        report.append(String.format("Generated: %s\n",
                LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME)));
        report.append("------------------------------------------\n\n");

        // Position Summary
        report.append("POSITION SUMMARY\n");
        report.append("-----------------\n");
        for (String currency : portfolio.getAllCurrencies()) {
            CurrencyPosition pos = portfolio.getPosition(currency);
            if (!pos.isFlat()) {
                BigDecimal rate = rateProvider.getRate(currency);
                report.append(String.format("%s: %s (rate: %s)\n",
                        currency, pos.getAmount(), rate));
            }
        }

        if (portfolio.getAllCurrencies().isEmpty()) {
            report.append("No active positions\n");
        }
        report.append("\n");

        // Risk Metrics
        report.append("RISK METRICS\n");
        report.append("-----------\n");
        report.append(String.format("Portfolio Value: %s %s\n",
                riskAnalyzer.calculatePortfolioValueInBase(), portfolio.getBaseCurrency()));
        report.append(String.format("VaR (95%% confidence): %s %s\n",
                riskAnalyzer.calculateVAR95Percent(), portfolio.getBaseCurrency()));
        report.append(String.format("VaR (99%% confidence): %s %s\n",
                riskAnalyzer.calculateVAR99Percent(), portfolio.getBaseCurrency()));
        report.append("\n");

        // Risk by Position
        report.append("RISK BY POSITION (10% move scenario)\n");
        report.append("-----------------------------------\n");
        Map<String, BigDecimal> riskByPos = riskAnalyzer.calculateRiskByPosition();
        riskByPos.forEach((currency, risk) ->
                report.append(String.format("%s: %s\n", currency, risk)));

        if (riskByPos.isEmpty()) {
            report.append("No positions to analyze\n");
        }

        report.append("\n==========================================\n");
        return report.toString();
    }

    public String generatePositionSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Active Positions: ").append(portfolio.getNumberOfActivePositions()).append("\n");
        for (String currency : portfolio.getAllCurrencies()) {
            CurrencyPosition pos = portfolio.getPosition(currency);
            summary.append(String.format("  %s: %s\n", currency, pos));
        }
        return summary.toString();
    }
}
