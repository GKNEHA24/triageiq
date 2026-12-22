package com.triageiq.api.report;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "failures")
public class Failure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private Report report;

    @Column(name = "test_name", nullable = false)
    private String testName;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "fingerprint", length = 16)
    private String fingerprint;

    protected Failure() {
    }

    public Failure(Report report, String testName, String errorMessage) {
        this.report = report;
        this.testName = testName;
        this.errorMessage = errorMessage;
        this.fingerprint = ErrorFingerprint.of(errorMessage);
    }

    public Long getId() { return id; }
    public Report getReport() { return report; }
    public String getTestName() { return testName; }
    public String getErrorMessage() { return errorMessage; }
    public String getFingerprint() { return fingerprint; }
}
