package com.triageiq.api.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class JUnitXmlParserTest {

    private final JUnitXmlParser parser = new JUnitXmlParser();

    @Test
    void returnsOnlyFailedTests() {
        String xml = """
            <testsuite name="demo" tests="3">
              <testcase classname="auth.LoginTest" name="test_login">
                <failure message="Timeout after 30s">stack trace</failure>
              </testcase>
              <testcase classname="auth.LoginTest" name="test_logout"/>
              <testcase classname="upload.UploadTest" name="test_upload">
                <error message="File not found">trace</error>
              </testcase>
            </testsuite>
            """;

        var failures = parser.parse(xml);

        assertThat(failures).hasSize(2);
        assertThat(failures.get(0).testName()).isEqualTo("auth.LoginTest.test_login");
        assertThat(failures.get(0).errorMessage()).isEqualTo("Timeout after 30s");
    }

    @Test
    void rejectsBrokenXml() {
        assertThatThrownBy(() -> parser.parse("not xml"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
