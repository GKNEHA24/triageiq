package com.triageiq.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.jayway.jsonpath.JsonPath;
import com.triageiq.api.report.Failure;
import com.triageiq.api.report.FailureRepository;
import com.triageiq.api.report.JUnitXmlParser;
import com.triageiq.api.report.ReportRepository;
import com.triageiq.api.report.TestResultRepository;

@Testcontainers
@SpringBootTest(properties = {
        "triageiq.auth.username=admin",
        "triageiq.auth.password=test-password-123",
        "triageiq.jwt.secret=test-secret-key-for-integration-tests-0123456789"
})
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    private static final String PASSWORD = "test-password-123";

    private static final String SAMPLE = """
            <testsuite name="demo" tests="4">
              <testcase classname="auth.LoginTest" name="test_login"><failure message="Timeout after 30s">trace</failure></testcase>
              <testcase classname="api.HealthTest" name="test_health"><failure message="Timeout after 45s">trace</failure></testcase>
              <testcase classname="upload.UploadTest" name="test_upload"><error message="File not found">trace</error></testcase>
              <testcase classname="auth.LoginTest" name="test_logout"/>
            </testsuite>
            """;

    private static final String ONE_TIMEOUT = """
            <testsuite name="beta" tests="1">
              <testcase classname="beta.SlowTest" name="test_slow"><failure message="Timeout after 99s">trace</failure></testcase>
            </testsuite>
            """;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    FailureRepository failureRepository;

    @Autowired
    ReportRepository reportRepository;

    @Autowired
    TestResultRepository testResultRepository;

    @BeforeEach
    void cleanDatabase() {
        testResultRepository.deleteAll();
        failureRepository.deleteAll();
        reportRepository.deleteAll();
    }

    private String loginAndGetToken() throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    private void upload(String token, String project, String fileName, String xml) throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", fileName, "application/xml", xml.getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/reports/upload")
                        .file(file)
                        .param("project", project)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated());
    }

    private static String fingerprintFor(List<Failure> failures, String message) {
        return failures.stream()
                .filter(f -> message.equals(f.getErrorMessage()))
                .findFirst().orElseThrow()
                .getFingerprint();
    }

    @Test
    void loginReturnsTokenAndRejectsWrongPassword() throws Exception {
        assertThat(loginAndGetToken()).isNotBlank();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointsNeedAValidToken() throws Exception {
        mockMvc.perform(get("/api/v1/failures")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/failures").header("Authorization", "Bearer abc"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/health")).andExpect(status().isOk());
    }

    @Test
    void uploadStoresFailuresWithFingerprints() throws Exception {
        upload(loginAndGetToken(), "demo", "report.xml", SAMPLE);

        List<Failure> failures = failureRepository.findAll();
        assertThat(failures).hasSize(3);
        assertThat(fingerprintFor(failures, "Timeout after 30s"))
                .isEqualTo(fingerprintFor(failures, "Timeout after 45s"))
                .isNotEqualTo(fingerprintFor(failures, "File not found"));
    }

    @Test
    void groupsCountFailuresByCause() throws Exception {
        String token = loginAndGetToken();
        upload(token, "demo", "report.xml", SAMPLE);

        mockMvc.perform(get("/api/v1/failure-groups").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].count").value(2))
                .andExpect(jsonPath("$[0].distinctTests").value(2))
                .andExpect(jsonPath("$[1].count").value(1))
                .andExpect(jsonPath("$[1].sampleMessage").value("File not found"));
    }

    @Test
    void brokenXmlIsRejectedAndNothingIsStored() throws Exception {
        String token = loginAndGetToken();
        MockMultipartFile file = new MockMultipartFile(
                "file", "bad.xml", "application/xml", "not xml".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/v1/reports/upload")
                        .file(file)
                        .param("project", "demo")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());

        assertThat(reportRepository.count()).isZero();
        assertThat(failureRepository.count()).isZero();
    }

    @Test
    void groupsCanBeFilteredByProject() throws Exception {
        String token = loginAndGetToken();
        upload(token, "alpha", "a.xml", SAMPLE);
        upload(token, "beta", "b.xml", ONE_TIMEOUT);

        mockMvc.perform(get("/api/v1/failure-groups").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$[0].count").value(3));

        mockMvc.perform(get("/api/v1/failure-groups").param("project", "beta")
                        .header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].count").value(1));

        mockMvc.perform(get("/api/v1/failure-groups").param("project", "alpha")
                        .header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void uploadStoresEveryTestResultIncludingPassedOnes() throws Exception {
        upload(loginAndGetToken(), "demo", "report.xml", SAMPLE);

        var results = testResultRepository.findAll();
        assertThat(results).hasSize(4);
        assertThat(results).filteredOn(r -> r.getStatus() == JUnitXmlParser.Status.PASSED).hasSize(1);
        assertThat(results).filteredOn(r -> r.getStatus() == JUnitXmlParser.Status.FAILED).hasSize(3);
        assertThat(failureRepository.count()).isEqualTo(3);
    }

    private static String runXml(boolean aFails) {
        String a = aFails
                ? "<testcase classname=\"s.S\" name=\"a\"><failure message=\"flaky boom\">t</failure></testcase>"
                : "<testcase classname=\"s.S\" name=\"a\"/>";
        return "<testsuite name=\"s\">" + a
                + "<testcase classname=\"s.S\" name=\"b\"/>"
                + "<testcase classname=\"s.S\" name=\"c\"><failure message=\"always\">t</failure></testcase>"
                + "</testsuite>";
    }

    @Test
    void flakyTestsAreFlaggedButConsistentFailuresAreNot() throws Exception {
        String token = loginAndGetToken();
        upload(token, "demo", "r1.xml", runXml(true));
        upload(token, "demo", "r2.xml", runXml(false));
        upload(token, "demo", "r3.xml", runXml(true));

        mockMvc.perform(get("/api/v1/flaky-tests").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].testName").value("s.S.a"))
                .andExpect(jsonPath("$[0].runs").value(3))
                .andExpect(jsonPath("$[0].passes").value(1))
                .andExpect(jsonPath("$[0].failures").value(2))
                .andExpect(jsonPath("$[0].failureRate").value(0.67));
    }

    @Test
    void flakyTestsRespectTheProjectFilterAndNeedAToken() throws Exception {
        String token = loginAndGetToken();
        upload(token, "demo", "r1.xml", runXml(true));
        upload(token, "demo", "r2.xml", runXml(false));
        upload(token, "other", "r3.xml", runXml(true));

        mockMvc.perform(get("/api/v1/flaky-tests").param("project", "demo")
                        .header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/v1/flaky-tests").param("project", "other")
                        .header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/v1/flaky-tests")).andExpect(status().isUnauthorized());
    }
}
