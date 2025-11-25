package com.zoltanski;

import java.math.BigDecimal;

public class FXApplication {
    public static void main(String[] args) {
        // Create portfolio and dependencies
        FXPortfolio portfolio = new FXPortfolio("DESK-001", "USD");
        ExchangeRateProvider rateProvider = new ExchangeRateProvider("USD");

        // Initialize risk analyzer
        RiskAnalyzer riskAnalyzer = new RiskAnalyzer(portfolio, rateProvider);

        // Initialize validator with business constraints
        PositionValidator validator = new PositionValidator(
                portfolio,
                riskAnalyzer,
                new BigDecimal("10000000"),  // max position size
                new BigDecimal("500000"),    // max portfolio risk
                5                             // max currencies
        );

        // Initialize reporting engine
        FXReportingEngine reportEngine = new FXReportingEngine(
                portfolio, riskAnalyzer, rateProvider);

        // Add transactions
        portfolio.addTransaction("EUR", new BigDecimal("1000000"));
        portfolio.addTransaction("GBP", new BigDecimal("500000"));
        portfolio.addTransaction("JPY", new BigDecimal("100000000"));

        // Validate new transaction
        PositionValidator.ValidationResult result =
                validator.validateNewTransaction("EUR", new BigDecimal("2000000"));
        System.out.println("Validation: " + result);

        // Generate report
        System.out.println(reportEngine.generateFullReport());

        // Check specific risks
        System.out.println("EUR 10% move risk: " +
                riskAnalyzer.calculateRiskOn10PercentMove("EUR"));
    }
}
