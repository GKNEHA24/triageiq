package com.triageiq.api.report;

public record FlakyTestRow(String testName, Long runs, Long failures) {
}
