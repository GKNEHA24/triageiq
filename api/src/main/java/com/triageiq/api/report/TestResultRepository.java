package com.triageiq.api.report;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    @Query("""
            select new com.triageiq.api.report.FlakyTestRow(
                t.testName, count(t), count(case when t.status = :failed then 1 end))
            from TestResult t
            where t.status <> :skipped
            group by t.testName
            having count(case when t.status = :failed then 1 end) > 0
               and count(case when t.status = :passed then 1 end) > 0
            """)
    List<FlakyTestRow> findFlakyRows(
            @Param("failed") JUnitXmlParser.Status failed,
            @Param("passed") JUnitXmlParser.Status passed,
            @Param("skipped") JUnitXmlParser.Status skipped);

    @Query("""
            select new com.triageiq.api.report.FlakyTestRow(
                t.testName, count(t), count(case when t.status = :failed then 1 end))
            from TestResult t
            where t.status <> :skipped and t.report.project = :project
            group by t.testName
            having count(case when t.status = :failed then 1 end) > 0
               and count(case when t.status = :passed then 1 end) > 0
            """)
    List<FlakyTestRow> findFlakyRowsByProject(
            @Param("project") String project,
            @Param("failed") JUnitXmlParser.Status failed,
            @Param("passed") JUnitXmlParser.Status passed,
            @Param("skipped") JUnitXmlParser.Status skipped);

    default List<FlakyTestRow> findFlaky() {
        return findFlakyRows(JUnitXmlParser.Status.FAILED, JUnitXmlParser.Status.PASSED,
                JUnitXmlParser.Status.SKIPPED);
    }

    default List<FlakyTestRow> findFlakyByProject(String project) {
        return findFlakyRowsByProject(project, JUnitXmlParser.Status.FAILED,
                JUnitXmlParser.Status.PASSED, JUnitXmlParser.Status.SKIPPED);
    }
}
