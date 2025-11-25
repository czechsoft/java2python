```python
from decimal import Decimal
from collections import defaultdict

class FXPortfolio:
    def __init__(self, portfolio_id, base_currency):
        self.portfolio_id = portfolio_id
        self.base_currency = base_currency
        self.positions = {}

    def add_transaction(self, currency, amount):
        if currency == self.base_currency:
            raise ValueError(f"Cannot trade base currency: {self.base_currency}")

        current = self.positions.get(
            currency,
            CurrencyPosition(currency, Decimal('0'))
        )

        self.positions[currency] = current.add(amount)

    def get_position(self, currency):
        return self.positions.get(
            currency,
            CurrencyPosition(currency, Decimal('0'))
        )

    def get_all_currencies(self):
        return set(self.positions.keys())

    def get_all_positions(self):
        return dict(self.positions)

    def get_total_exposure(self, currency):
        return self.get_position(currency).get_absolute_amount()

    def get_number_of_active_positions(self):
        return sum(1 for pos in self.positions.values() if not pos.is_flat())

    def get_portfolio_id(self):
        return self.portfolio_id

    def get_base_currency(self):
        return self.base_currency

    def close_position(self, currency):
        self.positions.pop(currency, None)

    def close_all_positions(self):
        self.positions.clear()

    def __str__(self):
        return f"FXPortfolio{{id='{self.portfolio_id}', base='{self.base_currency}', positions={len(self.positions)}}}"
```