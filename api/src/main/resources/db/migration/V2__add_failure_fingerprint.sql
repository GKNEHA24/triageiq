ALTER TABLE failures ADD COLUMN fingerprint VARCHAR(16);
CREATE INDEX idx_failures_fingerprint ON failures(fingerprint);
