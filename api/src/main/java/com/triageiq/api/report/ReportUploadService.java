package com.triageiq.api.report;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportUploadService {

    private final ReportRepository reportRepository;
    private final FailureRepository failureRepository;
    private final JUnitXmlParser parser = new JUnitXmlParser();

    public ReportUploadService(ReportRepository reportRepository, FailureRepository failureRepository) {
        this.reportRepository = reportRepository;
        this.failureRepository = failureRepository;
    }

    public record UploadResult(Long reportId, int failureCount) {
    }

    @Transactional
    public UploadResult upload(String project, String fileName, String xml) {
        List<JUnitXmlParser.ParsedFailure> parsed = parser.parse(xml);
        Report report = reportRepository.save(new Report(project, fileName));
        List<Failure> failures = parsed.stream()
                .map(p -> new Failure(report, p.testName(), p.errorMessage()))
                .toList();
        failureRepository.saveAll(failures);
        return new UploadResult(report.getId(), failures.size());
    }
}
