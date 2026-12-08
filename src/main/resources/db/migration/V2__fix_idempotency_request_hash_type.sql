
-- Change request_hash from fixed-length CHAR to VARCHAR.
-- SHA-256 hashes are stored as 64-character hexadecimal strings.
ALTER TABLE idempotency_records
ALTER COLUMN request_hash TYPE VARCHAR(64);
