package com.triageiq.api.report;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "test_results")
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private Report report;

    @Column(name = "test_name", nullable = false, length = 500)
    private String testName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private JUnitXmlParser.Status status;

    protected TestResult() {
    }

    public TestResult(Report report, String testName, JUnitXmlParser.Status status) {
        this.report = report;
        this.testName = testName;
        this.status = status;
    }

    public Long getId() { return id; }
    public Report getReport() { return report; }
    public String getTestName() { return testName; }
    public JUnitXmlParser.Status getStatus() { return status; }
}
