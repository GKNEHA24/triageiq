package com.triageiq.api.report;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/failure-groups")
public class FailureGroupController {

    private final FailureRepository failureRepository;

    public FailureGroupController(FailureRepository failureRepository) {
        this.failureRepository = failureRepository;
    }

    @GetMapping
    public List<FailureGroup> list(@RequestParam(required = false) String project) {
        return (project == null || project.isBlank())
                ? failureRepository.findGroups()
                : failureRepository.findGroupsByProject(project);
    }
}
