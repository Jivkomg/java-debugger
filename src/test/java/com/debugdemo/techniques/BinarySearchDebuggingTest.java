package com.debugdemo.techniques;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * DEMO: Write the failing test FIRST — this is your reproducible proof.
 * The bug is not fixed until this test is green.
 */
class BinarySearchDebuggingTest {

    @Test
    @DisplayName("pipeline should preserve underscores in output")
    void pipelineShouldPreserveUnderscores() {
        String result = BinarySearchDebuggingDemo.pipeline("Hello World 123");

        // This test FAILS because stage6 replaces underscores with hyphens
        assertThat(result)
                .as("Pipeline should produce underscore-separated, uppercase output")
                .isEqualTo("HELLO_WORLD_123_PROCESSED_VALIDATED_ENCODED_FINAL");
    }

    @Test
    @DisplayName("pipeline should handle single word input")
    void pipelineSingleWord() {
        String result = BinarySearchDebuggingDemo.pipeline("test");

        assertThat(result)
                .startsWith("TEST")
                .endsWith("_FINAL");
    }
}
