

CREATE INDEX idx_payment_events_scan_status
ON payment_events (
    status
);

CREATE INDEX idx_payment_service_workers_scan_workers
ON payment_service_workers (
    worker_name
);


