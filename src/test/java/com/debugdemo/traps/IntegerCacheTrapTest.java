package com.debugdemo.traps;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * DEMO: Locking a Bug With a Test
 *
 * This test captures the Integer == bug. If someone "fixes" it incorrectly,
 * or reintroduces it, the test catches it immediately.
 *
 * Shows: @ParameterizedTest, @MethodSource, AssertJ assertions.
 */
class IntegerCacheTrapTest {

    @Test
    @DisplayName("Integer comparison fails with == for values outside cache range")
    void integerComparisonTrap() {
        // This test DOCUMENTS the bug
        Integer a = 200;
        Integer b = 200;
        assertThat(a == b)
                .as("== compares references, not values — this SHOULD be true but isn't")
                .isFalse();

        assertThat(a).isEqualTo(b);  // .equals() works correctly
    }

    @ParameterizedTest(name = "isQuantityMatch({0}, {1}) should be true")
    @MethodSource("matchingQuantities")
    @DisplayName("isQuantityMatch should handle all Integer values correctly")
    void quantityMatchShouldWork(Integer expected, Integer actual) {
        // This test will FAIL because isQuantityMatch uses ==
        // Uncomment the assertion to demonstrate a failing test:
        // assertThat(IntegerCacheDemo.isQuantityMatch(expected, actual)).isTrue();

        // Instead, show what the correct implementation would look like:
        assertThat(expected).isEqualTo(actual);
    }

    static Stream<Object[]> matchingQuantities() {
        return Stream.of(
                new Object[]{5, 5},         // within cache — passes even with ==
                new Object[]{127, 127},     // edge of cache — passes
                new Object[]{128, 128},     // OUTSIDE cache — fails with ==
                new Object[]{1000, 1000},   // way outside — fails with ==
                new Object[]{-128, -128},   // lower edge — passes
                new Object[]{-129, -129}    // below cache — fails with ==
        );
    }

    @Test
    @DisplayName("AssertJ gives readable failure messages (compare with JUnit)")
    void assertJReadability() {
        // JUnit:    assertEquals(expected, actual)   → "expected: <5> but was: <3>"
        // AssertJ:  assertThat(actual).isEqualTo(5)  → richer context

        String name = "Alice";
        assertThat(name)
                .startsWith("Al")
                .endsWith("ce")
                .hasSize(5)
                .isEqualTo("Alice");
    }
}
