package com.triageiq.api.report;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportRepository reportRepository;

    public ReportController(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public record ReportResponse(Long id, String project, String fileName, OffsetDateTime uploadedAt) {
    }

    @GetMapping
    public List<ReportResponse> list() {
        return reportRepository.findAll().stream()
                .map(r -> new ReportResponse(r.getId(), r.getProject(), r.getFileName(), r.getUploadedAt()))
                .toList();
    }
}