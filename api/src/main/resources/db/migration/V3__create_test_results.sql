CREATE TABLE test_results (
  id         BIGSERIAL PRIMARY KEY,
  report_id  BIGINT       NOT NULL REFERENCES reports(id) ON DELETE CASCADE,
  test_name  VARCHAR(500) NOT NULL,
  status     VARCHAR(10)  NOT NULL CHECK (status IN ('PASSED', 'FAILED', 'SKIPPED'))
);

CREATE INDEX idx_test_results_report_id ON test_results(report_id);
CREATE INDEX idx_test_results_test_name ON test_results(test_name);
