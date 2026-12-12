package com.triageiq.api.report;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportRepository reportRepository;

    public ReportController(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public record ReportResponse(Long id, String project, String fileName, OffsetDateTime uploadedAt) {
    }

    public record CreateReportRequest(String project, String fileName) {
    }

    @GetMapping
    public List<ReportResponse> list() {
        return reportRepository.findAll().stream()
                .map(ReportController::toResponse)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse create(@RequestBody CreateReportRequest request) {
        if (isBlank(request.project()) || isBlank(request.fileName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "project and fileName are required");
        }
        Report saved = reportRepository.save(new Report(request.project(), request.fileName()));
        return toResponse(saved);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static ReportResponse toResponse(Report r) {
        return new ReportResponse(r.getId(), r.getProject(), r.getFileName(), r.getUploadedAt());
    }
}
