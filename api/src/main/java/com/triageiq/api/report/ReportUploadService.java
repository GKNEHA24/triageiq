package com.triageiq.api.report;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportUploadService {

    private final ReportRepository reportRepository;
    private final FailureRepository failureRepository;
    private final TestResultRepository testResultRepository;
    private final JUnitXmlParser parser = new JUnitXmlParser();

    public ReportUploadService(ReportRepository reportRepository,
                               FailureRepository failureRepository,
                               TestResultRepository testResultRepository) {
        this.reportRepository = reportRepository;
        this.failureRepository = failureRepository;
        this.testResultRepository = testResultRepository;
    }

    public record UploadResult(Long reportId, int testCount, int failureCount) {
    }

    @Transactional
    public UploadResult upload(String project, String fileName, String xml) {
        List<JUnitXmlParser.ParsedTestCase> parsed = parser.parseAll(xml);
        Report report = reportRepository.save(new Report(project, fileName));

        List<TestResult> results = parsed.stream()
                .map(t -> new TestResult(report, t.testName(), t.status()))
                .toList();
        testResultRepository.saveAll(results);

        List<Failure> failures = parsed.stream()
                .filter(t -> t.status() == JUnitXmlParser.Status.FAILED)
                .map(t -> new Failure(report, t.testName(), t.errorMessage()))
                .toList();
        failureRepository.saveAll(failures);

        return new UploadResult(report.getId(), results.size(), failures.size());
    }
}
