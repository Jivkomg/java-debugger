package com.debugdemo.workflow;

import com.debugdemo.model.Order;
import com.debugdemo.model.OrderProcessor;
import com.debugdemo.model.OrderProcessor.OrderResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;

/**
 * DEMO: The Full Bug-Fix Workflow as Tests
 *
 * 1. Write a FAILING test that reproduces the bug
 * 2. Fix the bug
 * 3. Test goes green
 * 4. Add boundary-condition tests with @ParameterizedTest
 * 5. Run mutation testing (mvn org.pitest:pitest-maven:mutationCoverage)
 *    to verify the test would catch the bug if it were reintroduced
 */
class BugFixWorkflowTest {

    @Test
    @DisplayName("Order total should match BigDecimal calculation")
    void orderTotalPrecision() {
        Order order = new Order("ORD-1", "Test");
        order.addItem("A", 1, new BigDecimal("0.10"));
        order.addItem("B", 1, new BigDecimal("0.20"));

        double unsafeTotal = order.getTotal();
        BigDecimal safeTotal = order.getTotalSafe();

        // Demonstrates the floating-point precision issue
        assertThat(safeTotal).isEqualByComparingTo(new BigDecimal("0.30"));

        // The double version may or may not equal 0.3 exactly
        // This is the ACTUAL bug: using double for money
        assertThat(unsafeTotal)
                .as("Double arithmetic has precision issues")
                .isCloseTo(0.30, within(1e-10));
    }

    @Test
    @DisplayName("Discount applied when subtotal exceeds threshold")
    void discountApplied() {
        Order order = new Order("ORD-2", "Test");
        order.addItem("Expensive", 1, new BigDecimal("150.00"));

        OrderResult result = new OrderProcessor().process(order);

        assertThat(result.discount())
                .as("10% discount on orders over $100")
                .isCloseTo(15.0, within(0.01));
    }

    @Test
    @DisplayName("No discount when subtotal is below threshold")
    void noDiscountBelowThreshold() {
        Order order = new Order("ORD-3", "Test");
        order.addItem("Cheap", 1, new BigDecimal("50.00"));

        OrderResult result = new OrderProcessor().process(order);

        assertThat(result.discount()).isZero();
    }

    @ParameterizedTest(name = "Order of ${0} should have shipping = ${1}")
    @CsvSource({
            "10.00, 5.99",
            "49.99, 5.99",
            "50.00, 0.00",
            "100.00, 0.00"
    })
    @DisplayName("Shipping fee boundary conditions")
    void shippingFeeBoundary(String price, String expectedShipping) {
        Order order = new Order("ORD-SHIP", "Test");
        order.addItem("Item", 1, new BigDecimal(price));

        OrderResult result = new OrderProcessor().process(order);

        assertThat(result.shipping())
                .isCloseTo(Double.parseDouble(expectedShipping), within(0.01));
    }

    @Test
    @DisplayName("Empty order should be rejected")
    void emptyOrderRejected() {
        Order order = new Order("ORD-EMPTY", "Test");

        assertThatThrownBy(() -> new OrderProcessor().process(order))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no items");
    }

    @ParameterizedTest(name = "Invalid quantity: {0}")
    @MethodSource("invalidQuantities")
    @DisplayName("Orders with invalid quantities should be rejected")
    void invalidQuantityRejected(int quantity) {
        Order order = new Order("ORD-INV", "Test");
        order.addItem("Item", quantity, new BigDecimal("10.00"));

        assertThatThrownBy(() -> new OrderProcessor().process(order))
                .isInstanceOf(IllegalArgumentException.class);
    }

    static Stream<Integer> invalidQuantities() {
        return Stream.of(0, -1, -100);
    }
}
