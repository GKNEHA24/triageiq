package com.triageiq.api.report;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FailureTest {

    @Test
    void sameCauseGetsSameFingerprint() {
        Failure a = new Failure(null, "test_a", "Timeout after 30s");
        Failure b = new Failure(null, "test_b", "Timeout after 45s");
        assertThat(a.getFingerprint()).isEqualTo(b.getFingerprint());
    }

    @Test
    void differentCauseGetsDifferentFingerprint() {
        Failure a = new Failure(null, "test_a", "Timeout after 30s");
        Failure b = new Failure(null, "test_b", "File not found");
        assertThat(a.getFingerprint()).isNotEqualTo(b.getFingerprint());
    }
}
