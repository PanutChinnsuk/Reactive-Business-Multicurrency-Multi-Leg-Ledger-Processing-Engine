
CREATE INDEX idx_customers_scan_user
ON customers(
    user_id
);

CREATE INDEX idx_customer_type_list_scan_type
ON customer_type_list(
    type_enum
);

CREATE INDEX idx_customer_types_scan_duplicates
ON customer_types(
    customer_id,
    customer_type_list_element_id
);

CREATE INDEX idx_user_activation_codes_scan_valid
ON customer_user_activation_codes(
    code
);


CREATE INDEX idx_user_activation_codes_scan_revokes
ON customer_user_activation_codes(
    customer_id,
    revoked,
    expires_at
);








