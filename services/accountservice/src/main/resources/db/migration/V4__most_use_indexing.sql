


CREATE INDEX idx_account_overdrafts_scan_status
ON account_overdrafts (
    account_id,
    status
);



CREATE INDEX idx_account_profiles_scan_number
ON account_profiles (
    account_number
);


CREATE INDEX idx_account_service_workers_scan_worker
ON account_service_workers (
    worker_name
);


CREATE INDEX idx_internal_account_branches_scan_branch
ON internal_account_branches (
    branch
);


CREATE INDEX idx_internal_accounts_scan_purpose
ON internal_accounts (
    internal_account_branch_id,
    internal_account_type,
    account_id
);



CREATE INDEX idx_account_processed_balance_change_events_scan_event
ON account_processed_balance_change_events (
    event_id
);




