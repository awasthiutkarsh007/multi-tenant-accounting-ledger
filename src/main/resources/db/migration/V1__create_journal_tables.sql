
-- =========================================================
-- V1: Core multi-tenant accounting ledger schema
-- Database: PostgreSQL
-- =========================================================

-- 1. Tenants
CREATE TABLE tenants (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Journal entries
CREATE TABLE journal_entries (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    entry_date DATE NOT NULL,
    description VARCHAR(500) NOT NULL,
    reversal_of_entry_id UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_journal_entry_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES tenants(id),

    CONSTRAINT uq_journal_entry_tenant_id
        UNIQUE (tenant_id, id),

    CONSTRAINT fk_reversal_original_entry
        FOREIGN KEY (tenant_id, reversal_of_entry_id)
        REFERENCES journal_entries(tenant_id, id),

    CONSTRAINT chk_journal_description
        CHECK (LENGTH(TRIM(description)) > 0)
);

-- An original entry can only be reversed once per tenant.
CREATE UNIQUE INDEX uq_journal_entry_reversal
    ON journal_entries(tenant_id, reversal_of_entry_id)
    WHERE reversal_of_entry_id IS NOT NULL;

-- 3. Journal lines
CREATE TABLE journal_lines (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    journal_entry_id UUID NOT NULL,
    line_number INTEGER NOT NULL,
    account_code VARCHAR(100) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    direction VARCHAR(6) NOT NULL,

    CONSTRAINT fk_journal_line_entry
        FOREIGN KEY (tenant_id, journal_entry_id)
        REFERENCES journal_entries(tenant_id, id),

    CONSTRAINT uq_journal_line_number
        UNIQUE (tenant_id, journal_entry_id, line_number),

    CONSTRAINT chk_journal_line_amount
        CHECK (amount > 0),

    CONSTRAINT chk_journal_line_direction
        CHECK (direction IN ('DEBIT', 'CREDIT')),

    CONSTRAINT chk_journal_line_number
        CHECK (line_number > 0),

    CONSTRAINT chk_account_code
        CHECK (LENGTH(TRIM(account_code)) > 0)
);

-- 4. Idempotency records
CREATE TABLE idempotency_records (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    idempotency_key VARCHAR(255) NOT NULL,
    request_hash CHAR(64) NOT NULL,
    journal_entry_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_idempotency_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES tenants(id),

    CONSTRAINT fk_idempotency_journal_entry
        FOREIGN KEY (tenant_id, journal_entry_id)
        REFERENCES journal_entries(tenant_id, id),

    CONSTRAINT uq_tenant_idempotency_key
        UNIQUE (tenant_id, idempotency_key)
);

-- 5. Payment webhook events
CREATE TABLE payment_events (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    event_id VARCHAR(255) NOT NULL,
    payload_hash CHAR(64) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    journal_entry_id UUID,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMPTZ,
    last_error TEXT,

    CONSTRAINT fk_payment_event_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES tenants(id),

    CONSTRAINT fk_payment_event_journal_entry
        FOREIGN KEY (tenant_id, journal_entry_id)
        REFERENCES journal_entries(tenant_id, id),

    CONSTRAINT uq_tenant_payment_event
        UNIQUE (tenant_id, event_id),

    CONSTRAINT chk_payment_event_status
        CHECK (status IN ('RECEIVED', 'PROCESSED', 'FAILED'))
);

-- 6. Indexes for common queries
CREATE INDEX idx_journal_entries_tenant_date
    ON journal_entries(tenant_id, entry_date DESC);

CREATE INDEX idx_journal_lines_tenant_account
    ON journal_lines(tenant_id, account_code);

CREATE INDEX idx_journal_lines_entry
    ON journal_lines(tenant_id, journal_entry_id);

CREATE INDEX idx_payment_events_status
    ON payment_events(tenant_id, status);
