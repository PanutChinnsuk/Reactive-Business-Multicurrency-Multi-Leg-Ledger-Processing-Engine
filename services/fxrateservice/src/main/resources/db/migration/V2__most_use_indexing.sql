

CREATE INDEX idx_fx_rates_scan_rate
ON fx_rates (
    base_currency,
    quote_currency,
    timestamp
);


