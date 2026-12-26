package com.triageiq.api.report;

import java.util.Comparator;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/flaky-tests")
public class FlakyTestController {

    private final TestResultRepository testResultRepository;

    public FlakyTestController(TestResultRepository testResultRepository) {
        this.testResultRepository = testResultRepository;
    }

    public record FlakyTestResponse(String testName, long runs, long passes, long failures, double failureRate) {
    }

    @GetMapping
    public List<FlakyTestResponse> list(@RequestParam(required = false) String project) {
        List<FlakyTestRow> rows = (project == null || project.isBlank())
                ? testResultRepository.findFlaky()
                : testResultRepository.findFlakyByProject(project);

        return rows.stream()
                .map(r -> new FlakyTestResponse(
                        r.testName(),
                        r.runs(),
                        r.runs() - r.failures(),
                        r.failures(),
                        Math.round(r.failures() * 100.0 / r.runs()) / 100.0))
                .sorted(Comparator.comparingDouble(FlakyTestResponse::failureRate).reversed()
                        .thenComparing(Comparator.comparingLong(FlakyTestResponse::runs).reversed()))
                .toList();
    }
}
