package com.triageiq.api.report;

public record FailureGroup(String fingerprint, Long count, String sampleMessage, Long distinctTests) {
}
