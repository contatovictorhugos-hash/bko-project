CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY,
    action_type VARCHAR(255) NOT NULL,
    target_username VARCHAR(255) NOT NULL,
    performed_by VARCHAR(255) NOT NULL,
    details TEXT,
    timestamp TIMESTAMP NOT NULL
);
