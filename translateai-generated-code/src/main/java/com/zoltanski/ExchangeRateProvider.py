```python
from datetime import datetime
from decimal import Decimal

class ExchangeRateProvider:
    def __init__(self, base_currency):
        self.base_currency = base_currency
        self.rates_cache = {}
        self.last_update = datetime.now()
        # Initialize with sample rates
        self._initialize_sample_rates()

    def _initialize_sample_rates(self):
        self.rates_cache["EUR"] = Decimal("1.1050")
        self.rates_cache["GBP"] = Decimal("1.2750")
        self.rates_cache["JPY"] = Decimal("0.0069")
        self.rates_cache["CHF"] = Decimal("1.0920")
        self.rates_cache["AUD"] = Decimal("0.6530")
        self.rates_cache["CAD"] = Decimal("0.7350")

    def get_rate(self, target_currency):
        if target_currency not in self.rates_cache:
            raise ValueError(f"Rate not available for: {target_currency}")
        return self.rates_cache[target_currency]

    def update_rate(self, currency, rate):
        if rate <= Decimal("0"):
            raise ValueError("Exchange rate must be positive")
        self.rates_cache[currency] = rate
        self.last_update = datetime.now()

    def get_base_currency(self):
        return self.base_currency

    def get_last_update(self):
        return self.last_update

    def is_rate_available(self, currency):
        return currency in self.rates_cache
```