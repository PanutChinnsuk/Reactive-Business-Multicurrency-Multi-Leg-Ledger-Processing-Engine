

CREATE INDEX idx_user_role_list_scan_role
ON user_role_list (
    role_enum
);


CREATE INDEX idx_user_roles_scan_duplicates
ON user_roles (
    user_id,
    user_role_list_element_id
);
