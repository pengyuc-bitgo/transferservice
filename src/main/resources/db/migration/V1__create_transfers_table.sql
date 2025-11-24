-- Create transfers table
CREATE TABLE transfers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_account_id VARCHAR(100) NOT NULL,
    destination_account_id VARCHAR(100) NOT NULL,
    value DECIMAL(19, 4) NOT NULL,
    fee DECIMAL(19, 4) NOT NULL,
    state VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    transaction_reference VARCHAR(255),
    description VARCHAR(500)
);

-- Create indexes for efficient querying
CREATE INDEX idx_source_account ON transfers(source_account_id);
CREATE INDEX idx_destination_account ON transfers(destination_account_id);
CREATE INDEX idx_created_at ON transfers(created_at);
CREATE INDEX idx_state ON transfers(state);
CREATE INDEX idx_value ON transfers(value);

-- Create composite indexes for common query patterns
CREATE INDEX idx_source_created ON transfers(source_account_id, created_at);
CREATE INDEX idx_dest_created ON transfers(destination_account_id, created_at);
CREATE INDEX idx_state_created ON transfers(state, created_at);
