```python
from decimal import Decimal

class PositionValidator:
    def __init__(self, portfolio, risk_analyzer, max_position_size, max_portfolio_risk, max_currencies):
        self.portfolio = portfolio
        self.risk_analyzer = risk_analyzer
        self.max_position_size = max_position_size
        self.max_portfolio_risk = max_portfolio_risk
        self.max_currencies = max_currencies

    def validate_new_transaction(self, currency, amount):
        violations = []

        # Check if exceeds max position size
        current_position = self.portfolio.get_position(currency)
        new_amount = current_position.get_amount() + amount

        if abs(new_amount) > self.max_position_size:
            violations.append(
                f"Position size {abs(new_amount)} exceeds maximum {self.max_position_size} for {currency}"
            )

        # Check currency limit
        if currency not in self.portfolio.get_all_currencies() and \
                self.portfolio.get_number_of_active_positions() >= self.max_currencies:
            violations.append(
                f"Adding new currency would exceed limit of {self.max_currencies} currencies"
            )

        # Check portfolio risk
        if self.risk_analyzer.is_high_risk(self.max_portfolio_risk):
            violations.append(
                f"Portfolio risk exceeds maximum threshold of {self.max_portfolio_risk}"
            )

        return self.ValidationResult(len(violations) == 0, violations)

    def can_close_position(self, currency):
        position = self.portfolio.get_position(currency)
        return not position.is_flat()

    class ValidationResult:
        def __init__(self, valid, violations):
            self.valid = valid
            self.violations = violations

        def is_valid(self):
            return self.valid

        def get_violations(self):
            return self.violations

        def __str__(self):
            if self.valid:
                return "VALID"
            return "INVALID: " + "; ".join(self.violations)
```