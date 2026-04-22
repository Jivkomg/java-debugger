package com.debugdemo.traps;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * DEMO: Capturing the autoboxing NPE bug with a test.
 * The test documents the defect AND verifies the fix.
 */
class AutoboxingNpeTrapTest {

    @Test
    @DisplayName("getStock throws NPE on missing key due to autoboxing")
    void autoboxingNpeOnMissingKey() {
        Map<String, Integer> inventory = new HashMap<>();
        inventory.put("widgets", 100);

        assertThatThrownBy(() -> AutoboxingNpeDemo.getStock(inventory, "missing"))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getStockSafe returns 0 for missing key")
    void safeVersionHandlesMissingKey() {
        Map<String, Integer> inventory = new HashMap<>();
        inventory.put("widgets", 100);

        assertThat(AutoboxingNpeDemo.getStockSafe(inventory, "missing"))
                .isZero();
    }

    @Test
    @DisplayName("getStockSafe returns correct value for present key")
    void safeVersionReturnsCorrectValue() {
        Map<String, Integer> inventory = new HashMap<>();
        inventory.put("widgets", 100);

        assertThat(AutoboxingNpeDemo.getStockSafe(inventory, "widgets"))
                .isEqualTo(100);
    }
}
