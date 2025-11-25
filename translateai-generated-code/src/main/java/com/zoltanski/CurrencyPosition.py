```python
from decimal import Decimal, ROUND_HALF_UP

class CurrencyPosition:
    def __init__(self, currency: str, amount: Decimal):
        if currency is None:
            raise ValueError("Currency cannot be null")
        if amount is None:
            raise ValueError("Amount cannot be null")
        self.currency = currency
        self.amount = amount
        self.decimal_places = 2  # Standard FX decimal places

    def get_currency(self) -> str:
        return self.currency

    def get_amount(self) -> Decimal:
        return self.amount.quantize(Decimal(f"1.{'0' * self.decimal_places}"), rounding=ROUND_HALF_UP)

    def is_long(self) -> bool:
        return self.amount > Decimal("0")

    def is_short(self) -> bool:
        return self.amount < Decimal("0")

    def is_flat(self) -> bool:
        return self.amount == Decimal("0")

    def add(self, add_amount: Decimal) -> 'CurrencyPosition':
        return CurrencyPosition(self.currency, self.amount + add_amount)

    def get_absolute_amount(self) -> Decimal:
        return abs(self.amount)

    def __str__(self) -> str:
        return f"{self.currency}: {self.get_amount()}"

    def __eq__(self, other: object) -> bool:
        if not isinstance(other, CurrencyPosition):
            return False
        return self.currency == other.currency and self.amount == other.amount

    def __hash__(self) -> int:
        return hash((self.currency, self.amount))
```