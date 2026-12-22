package com.triageiq.api.report;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FailureRepository extends JpaRepository<Failure, Long> {

    @EntityGraph(attributePaths = "report")
    List<Failure> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "report")
    List<Failure> findByReportProjectOrderByIdDesc(String project);

    @Query("""
            select new com.triageiq.api.report.FailureGroup(
                f.fingerprint, count(f), min(f.errorMessage), count(distinct f.testName))
            from Failure f
            group by f.fingerprint
            order by count(f) desc, min(f.id)
            """)
    List<FailureGroup> findGroups();

    @Query("""
            select new com.triageiq.api.report.FailureGroup(
                f.fingerprint, count(f), min(f.errorMessage), count(distinct f.testName))
            from Failure f
            where f.report.project = :project
            group by f.fingerprint
            order by count(f) desc, min(f.id)
            """)
    List<FailureGroup> findGroupsByProject(@Param("project") String project);
}
