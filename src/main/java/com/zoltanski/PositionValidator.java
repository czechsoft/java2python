package com.zoltanski;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PositionValidator {
    private final FXPortfolio portfolio;
    private final RiskAnalyzer riskAnalyzer;
    private final BigDecimal maxPositionSize;
    private final BigDecimal maxPortfolioRisk;
    private final int maxCurrencies;

    public PositionValidator(FXPortfolio portfolio, RiskAnalyzer riskAnalyzer,
                             BigDecimal maxPositionSize, BigDecimal maxPortfolioRisk,
                             int maxCurrencies) {
        this.portfolio = portfolio;
        this.riskAnalyzer = riskAnalyzer;
        this.maxPositionSize = maxPositionSize;
        this.maxPortfolioRisk = maxPortfolioRisk;
        this.maxCurrencies = maxCurrencies;
    }

    public ValidationResult validateNewTransaction(String currency, BigDecimal amount) {
        List<String> violations = new ArrayList<>();

        // Check if exceeds max position size
        CurrencyPosition currentPosition = portfolio.getPosition(currency);
        BigDecimal newAmount = currentPosition.getAmount().add(amount);

        if (newAmount.abs().compareTo(maxPositionSize) > 0) {
            violations.add(String.format(
                    "Position size %s exceeds maximum %s for %s",
                    newAmount.abs(), maxPositionSize, currency));
        }

        // Check currency limit
        if (!portfolio.getAllCurrencies().contains(currency) &&
                portfolio.getNumberOfActivePositions() >= maxCurrencies) {
            violations.add(String.format(
                    "Adding new currency would exceed limit of %d currencies",
                    maxCurrencies));
        }

        // Check portfolio risk
        if (riskAnalyzer.isHighRisk(maxPortfolioRisk)) {
            violations.add(String.format(
                    "Portfolio risk exceeds maximum threshold of %s",
                    maxPortfolioRisk));
        }

        return new ValidationResult(violations.isEmpty(), violations);
    }

    public boolean canClosePosition(String currency) {
        CurrencyPosition position = portfolio.getPosition(currency);
        return !position.isFlat();
    }

    public static class ValidationResult {
        private final boolean valid;
        private final List<String> violations;

        public ValidationResult(boolean valid, List<String> violations) {
            this.valid = valid;
            this.violations = violations;
        }

        public boolean isValid() {
            return valid;
        }

        public List<String> getViolations() {
            return violations;
        }

        @Override
        public String toString() {
            if (valid) return "VALID";
            return "INVALID: " + String.join("; ", violations);
        }
    }
}
