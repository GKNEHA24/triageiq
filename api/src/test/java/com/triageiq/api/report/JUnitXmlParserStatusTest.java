package com.triageiq.api.report;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class JUnitXmlParserStatusTest {

    private static final String XML = """
            <testsuite name="demo" tests="4">
              <testcase classname="a.A" name="passes"/>
              <testcase classname="a.A" name="fails"><failure message="boom">t</failure></testcase>
              <testcase classname="a.A" name="errors"><error message="bad">t</error></testcase>
              <testcase classname="a.A" name="skipped"><skipped/></testcase>
            </testsuite>
            """;

    private final JUnitXmlParser parser = new JUnitXmlParser();

    @Test
    void readsEveryTestCaseWithItsStatus() {
        var all = parser.parseAll(XML);

        assertThat(all).extracting(JUnitXmlParser.ParsedTestCase::testName)
                .containsExactly("a.A.passes", "a.A.fails", "a.A.errors", "a.A.skipped");
        assertThat(all).extracting(JUnitXmlParser.ParsedTestCase::status)
                .containsExactly(
                        JUnitXmlParser.Status.PASSED,
                        JUnitXmlParser.Status.FAILED,
                        JUnitXmlParser.Status.FAILED,
                        JUnitXmlParser.Status.SKIPPED);
    }

    @Test
    void failedTestsKeepTheirMessage() {
        var all = parser.parseAll(XML);

        assertThat(all.get(1).errorMessage()).isEqualTo("boom");
        assertThat(all.get(0).errorMessage()).isNull();
    }

    @Test
    void parseStillReturnsOnlyFailures() {
        assertThat(parser.parse(XML)).hasSize(2);
    }
}
