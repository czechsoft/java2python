```python
from decimal import Decimal, ROUND_HALF_UP

class RiskAnalyzer:
    VAR_CONFIDENCE_95 = Decimal("1.645")
    VAR_CONFIDENCE_99 = Decimal("2.326")

    def __init__(self, portfolio, rate_provider):
        self.portfolio = portfolio
        self.rate_provider = rate_provider

    def calculate_risk_on_10_percent_move(self, currency):
        position = self.portfolio.get_position(currency)
        risk_factor = Decimal("0.10")
        return (position.get_absolute_amount() * risk_factor).quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)

    def calculate_portfolio_value_in_base(self):
        total_value = Decimal("0.00")

        for currency in self.portfolio.get_all_currencies():
            position = self.portfolio.get_position(currency)
            rate = self.rate_provider.get_rate(currency)
            currency_value = position.get_amount() * rate
            total_value += currency_value

        return total_value.quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)

    def calculate_var_95_percent(self):
        # Simplified VAR calculation: assumes 5% daily volatility across all positions
        volatility = Decimal("0.05")
        portfolio_value = self.calculate_portfolio_value_in_base()
        return (portfolio_value * self.VAR_CONFIDENCE_95 * volatility).quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)

    def calculate_var_99_percent(self):
        # Simplified VAR calculation: assumes 5% daily volatility across all positions
        volatility = Decimal("0.05")
        portfolio_value = self.calculate_portfolio_value_in_base()
        return (portfolio_value * self.VAR_CONFIDENCE_99 * volatility).quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)

    def calculate_risk_by_position(self):
        risk_map = {}

        for currency in self.portfolio.get_all_currencies():
            risk = self.calculate_risk_on_10_percent_move(currency)
            risk_map[currency] = risk

        return risk_map

    def is_high_risk(self, threshold):
        total_risk = sum(self.calculate_risk_by_position().values(), Decimal("0.00"))
        return total_risk > threshold

    def generate_risk_summary(self):
        summary = {}
        summary["Portfolio Value (Base)"] = str(self.calculate_portfolio_value_in_base())
        summary["VaR 95%"] = str(self.calculate_var_95_percent())
        summary["VaR 99%"] = str(self.calculate_var_99_percent())
        summary["Active Positions"] = str(self.portfolio.get_number_of_active_positions())
        return summary
```