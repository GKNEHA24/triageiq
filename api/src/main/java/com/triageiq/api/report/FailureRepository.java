package com.triageiq.api.report;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FailureRepository extends JpaRepository<Failure, Long> {

    @EntityGraph(attributePaths = "report")
    List<Failure> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "report")
    List<Failure> findByReportProjectOrderByIdDesc(String project);
}
