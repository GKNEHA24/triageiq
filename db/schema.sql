CREATE TABLE reports (
  id          BIGSERIAL PRIMARY KEY,
  project     VARCHAR(100) NOT NULL,
  file_name   VARCHAR(255) NOT NULL,
  uploaded_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE failures (
  id            BIGSERIAL PRIMARY KEY,
  report_id     BIGINT NOT NULL REFERENCES reports(id) ON DELETE CASCADE,
  test_name     VARCHAR(500) NOT NULL,
  error_message TEXT
);

CREATE INDEX idx_failures_report_id ON failures(report_id);