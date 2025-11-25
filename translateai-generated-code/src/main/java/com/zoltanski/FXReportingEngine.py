```python
from datetime import datetime
from collections import defaultdict

class FXReportingEngine:
    def __init__(self, portfolio, risk_analyzer, rate_provider):
        self.portfolio = portfolio
        self.risk_analyzer = risk_analyzer
        self.rate_provider = rate_provider

    def generate_full_report(self):
        report = []
        report.append("==========================================\n")
        report.append("FX PORTFOLIO REPORT\n")
        report.append("==========================================\n")
        report.append(f"Portfolio ID: {self.portfolio.get_portfolio_id()}\n")
        report.append(f"Base Currency: {self.portfolio.get_base_currency()}\n")
        report.append(f"Generated: {datetime.now().isoformat()}\n")
        report.append("------------------------------------------\n\n")

        # Position Summary
        report.append("POSITION SUMMARY\n")
        report.append("-----------------\n")
        for currency in self.portfolio.get_all_currencies():
            pos = self.portfolio.get_position(currency)
            if not pos.is_flat():
                rate = self.rate_provider.get_rate(currency)
                report.append(f"{currency}: {pos.get_amount()} (rate: {rate})\n")

        if not self.portfolio.get_all_currencies():
            report.append("No active positions\n")
        report.append("\n")

        # Risk Metrics
        report.append("RISK METRICS\n")
        report.append("-----------\n")
        report.append(f"Portfolio Value: {self.risk_analyzer.calculate_portfolio_value_in_base()} {self.portfolio.get_base_currency()}\n")
        report.append(f"VaR (95% confidence): {self.risk_analyzer.calculate_var_95_percent()} {self.portfolio.get_base_currency()}\n")
        report.append(f"VaR (99% confidence): {self.risk_analyzer.calculate_var_99_percent()} {self.portfolio.get_base_currency()}\n")
        report.append("\n")

        # Risk by Position
        report.append("RISK BY POSITION (10% move scenario)\n")
        report.append("-----------------------------------\n")
        risk_by_pos = self.risk_analyzer.calculate_risk_by_position()
        for currency, risk in risk_by_pos.items():
            report.append(f"{currency}: {risk}\n")

        if not risk_by_pos:
            report.append("No positions to analyze\n")

        report.append("\n==========================================\n")
        return ''.join(report)

    def generate_position_summary(self):
        summary = []
        summary.append(f"Active Positions: {self.portfolio.get_number_of_active_positions()}\n")
        for currency in self.portfolio.get_all_currencies():
            pos = self.portfolio.get_position(currency)
            summary.append(f"  {currency}: {pos}\n")
        return ''.join(summary)
```