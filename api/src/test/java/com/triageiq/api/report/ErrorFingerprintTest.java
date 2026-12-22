package com.triageiq.api.report;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ErrorFingerprintTest {

    @Test
    void sameCauseWithDifferentNumbersGivesSameFingerprint() {
        assertThat(ErrorFingerprint.of("Timeout after 30s"))
                .isEqualTo(ErrorFingerprint.of("Timeout after 45s"))
                .hasSize(16);
    }

    @Test
    void differentCausesGiveDifferentFingerprints() {
        assertThat(ErrorFingerprint.of("Timeout after 30s"))
                .isNotEqualTo(ErrorFingerprint.of("File not found"));
    }

    @Test
    void ignoresCaseAndExtraSpaces() {
        assertThat(ErrorFingerprint.of("File   NOT found"))
                .isEqualTo(ErrorFingerprint.of("file not found"));
    }

    @Test
    void ignoresIdsAndHexValues() {
        assertThat(ErrorFingerprint.of("User 3f2b8c1e-aaaa-bbbb-cccc-123456789abc not found at 0x7f3a"))
                .isEqualTo(ErrorFingerprint.of("User 99999999-aaaa-bbbb-cccc-000000000000 not found at 0x1b2c"));
    }

    @Test
    void missingMessageHasAStableFingerprint() {
        assertThat(ErrorFingerprint.of(null)).isEqualTo(ErrorFingerprint.of("   "));
    }
}
