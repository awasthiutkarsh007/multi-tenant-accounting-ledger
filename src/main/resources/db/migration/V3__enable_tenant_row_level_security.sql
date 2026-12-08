
-- =========================================================
-- V3: Enable PostgreSQL Row-Level Security
-- Purpose: Enforce tenant isolation at database level
-- =========================================================

-- 1. Enable and force RLS on journal entries
ALTER TABLE journal_entries ENABLE ROW LEVEL SECURITY;
ALTER TABLE journal_entries FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_journal_entries
    ON journal_entries
    USING (
        tenant_id = NULLIF(
            current_setting('app.current_tenant', true),
            ''
        )::UUID
    )
    WITH CHECK (
        tenant_id = NULLIF(
            current_setting('app.current_tenant', true),
            ''
        )::UUID
    );

-- 2. Enable and force RLS on journal lines
ALTER TABLE journal_lines ENABLE ROW LEVEL SECURITY;
ALTER TABLE journal_lines FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_journal_lines
    ON journal_lines
    USING (
        tenant_id = NULLIF(
            current_setting('app.current_tenant', true),
            ''
        )::UUID
    )
    WITH CHECK (
        tenant_id = NULLIF(
            current_setting('app.current_tenant', true),
            ''
        )::UUID
    );

-- 3. Enable and force RLS on idempotency records
ALTER TABLE idempotency_records ENABLE ROW LEVEL SECURITY;
ALTER TABLE idempotency_records FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_idempotency_records
    ON idempotency_records
    USING (
        tenant_id = NULLIF(
            current_setting('app.current_tenant', true),
            ''
        )::UUID
    )
    WITH CHECK (
        tenant_id = NULLIF(
            current_setting('app.current_tenant', true),
            ''
        )::UUID
    );

-- 4. Enable and force RLS on payment events
ALTER TABLE payment_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE payment_events FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_payment_events
    ON payment_events
    USING (
        tenant_id = NULLIF(
            current_setting('app.current_tenant', true),
            ''
        )::UUID
    )
    WITH CHECK (
        tenant_id = NULLIF(
            current_setting('app.current_tenant', true),
            ''
        )::UUID
    );
