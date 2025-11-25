```python
from decimal import Decimal

class FXApplication:
    @staticmethod
    def main():
        # Create portfolio and dependencies
        portfolio = FXPortfolio("DESK-001", "USD")
        rate_provider = ExchangeRateProvider("USD")

        # Initialize risk analyzer
        risk_analyzer = RiskAnalyzer(portfolio, rate_provider)

        # Initialize validator with business constraints
        validator = PositionValidator(
            portfolio,
            risk_analyzer,
            Decimal("10000000"),  # max position size
            Decimal("500000"),    # max portfolio risk
            5                     # max currencies
        )

        # Initialize reporting engine
        report_engine = FXReportingEngine(
            portfolio, risk_analyzer, rate_provider)

        # Add transactions
        portfolio.add_transaction("EUR", Decimal("1000000"))
        portfolio.add_transaction("GBP", Decimal("500000"))
        portfolio.add_transaction("JPY", Decimal("100000000"))

        # Validate new transaction
        result = validator.validate_new_transaction("EUR", Decimal("2000000"))
        print("Validation:", result)

        # Generate report
        print(report_engine.generate_full_report())

        # Check specific risks
        print("EUR 10% move risk:", risk_analyzer.calculate_risk_on_10_percent_move("EUR"))


# Assuming the other classes (FXPortfolio, ExchangeRateProvider, RiskAnalyzer, PositionValidator, FXReportingEngine)
# are implemented in Python with equivalent functionality.
```