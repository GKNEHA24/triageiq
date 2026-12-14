package com.triageiq.api.report;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/failures")
public class FailureController {

    private final FailureRepository failureRepository;

    public FailureController(FailureRepository failureRepository) {
        this.failureRepository = failureRepository;
    }

    public record FailureResponse(Long id, Long reportId, String project, String testName, String errorMessage) {
    }

    @GetMapping
    public List<FailureResponse> list(@RequestParam(required = false) String project) {
        List<Failure> failures = (project == null || project.isBlank())
                ? failureRepository.findAllByOrderByIdDesc()
                : failureRepository.findByReportProjectOrderByIdDesc(project);
        return failures.stream().map(FailureController::toResponse).toList();
    }

    @GetMapping("/{id}")
    public FailureResponse get(@PathVariable Long id) {
        return failureRepository.findById(id)
                .map(FailureController::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "failure not found"));
    }

    private static FailureResponse toResponse(Failure f) {
        return new FailureResponse(
                f.getId(),
                f.getReport().getId(),
                f.getReport().getProject(),
                f.getTestName(),
                f.getErrorMessage());
    }
}
