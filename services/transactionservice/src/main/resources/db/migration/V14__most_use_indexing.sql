

CREATE INDEX idx_transaction_balance_change_events_clearing
ON transaction_balance_change_events (
    status,
    created_at,
    transaction_id,
    balance_change_type,
    blacklist_expires_at

);

CREATE INDEX idx_transaction_balance_change_events_applying
ON transaction_balance_change_events (
    status,
    created_at,
    transaction_id,
    applying_expires_at

);

CREATE INDEX idx_transaction_balance_change_events_scan_transaction
ON transaction_balance_change_events (
    transaction_id
);



CREATE INDEX idx_transaction_fx_rate_service_fallback_scan_latest
ON transaction_fx_rate_service_fallback (
    base_currency,
    quote_currency,
    timestamp,
    cache_version,
    expires_at
);


CREATE INDEX idx_transaction_ledger_accounts_scan_code
ON transaction_ledger_accounts (
    code
);


CREATE INDEX idx_transaction_lines_scan_transaction
ON transaction_lines (
    transaction_id
);

CREATE INDEX idx_transaction_profiles_scan_reversed_transaction
ON transaction_profiles (
    reversed_of_transaction_id
);


CREATE INDEX idx_transaction_service_workers_scan_worker
ON transaction_service_workers (
    worker_name
);


CREATE INDEX idx_transaction_multi_currency_contents_scan_transaction
ON transaction_multi_currency_contents (
    transaction_id
);

CREATE INDEX idx_transaction_multi_fx_contents_scan_transaction
ON transaction_multi_fx_contents (
    transaction_id
);

CREATE INDEX idx_multi_fx_direction_contents_scan_transaction_line
ON transaction_multi_fx_direction_contents (
    transaction_line_id
);

CREATE INDEX idx_transaction_overdraft_content_scan_transaction
ON transaction_overdraft_content (
    transaction_id
);


