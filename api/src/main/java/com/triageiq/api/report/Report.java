package com.triageiq.api.report;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String project;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "uploaded_at", nullable = false)
    private OffsetDateTime uploadedAt = OffsetDateTime.now();

    protected Report() {
    }

    public Report(String project, String fileName) {
        this.project = project;
        this.fileName = fileName;
    }

    public Long getId() {
        return id;
    }

    public String getProject() {
        return project;
    }

    public String getFileName() {
        return fileName;
    }

    public OffsetDateTime getUploadedAt() {
        return uploadedAt;
    }
}