package com.debugdemo.stepping;

import com.debugdemo.model.Order;
import com.debugdemo.model.OrderProcessor;
import com.debugdemo.model.OrderProcessor.OrderResult;

import java.math.BigDecimal;

/**
 * DEMO: Step Mechanics — Step Over / Step Into / Step Out / Run to Cursor
 *
 * Set a breakpoint on the first line of main() and practice:
 *
 * 1. STEP OVER (F8)  — executes createTestOrder() without entering it
 * 2. STEP INTO (F7)  — enters createTestOrder() to see what happens inside
 * 3. STEP OUT  (Shift+F8) — when inside a method, finish it and return to caller
 * 4. RUN TO CURSOR (Alt+F9) — click on any line, debugger runs until it reaches
 *    that line. Faster than setting a temporary breakpoint.
 * 5. FORCE STEP INTO (Alt+Shift+F7) — steps into library/JDK methods that
 *    Step Into normally skips (e.g., BigDecimal.multiply)
 *
 * Also demonstrate:
 *
 * 6. RESET FRAME — re-execute the current method from the start.
 *    Useful when you missed something and want to replay without restarting.
 *    Note: this replays the entire method. For finer control, use Jump to Line (plugin).
 *
 * 7. FORCE RETURN — while inside a method, return a specific value immediately,
 *    skipping all remaining code. Right-click stack frame → Force Return.
 *    Try it on validateResult(): force-return to skip validation entirely.
 *
 * 8. SMART STEP INTO: (Shift + F7) when there are several method calls on a line,
 *    and you want to be specific about which method to enter
 */
public class StepMechanicsDemo {

    public static void main(String[] args) {
        Order order = createTestOrder();          // Step Into vs Step Over
        OrderProcessor processor = new OrderProcessor();
        OrderResult result = processor.process(order);  // Step Into the pipeline

        printResult(result);                      // Run to Cursor to skip here
        validateResult(result);
    }

    private static Order createTestOrder() {
        Order order = new Order("ORD-STEP", "Demo User");
        order.addItem("Alpha", 2, new BigDecimal("25.00"));
        order.addItem("Beta", 1, new BigDecimal("75.00"));
        order.addItem("Gamma", 3, new BigDecimal("10.00"));
        return order;
    }

    private static void printResult(OrderResult result) {
        System.out.println("=== Order Result ===");
        System.out.println("Subtotal:  " + result.subtotal());
        System.out.println("Discount:  " + result.discount());
        System.out.println("Shipping:  " + result.shipping());
        System.out.println("Total:     " + result.total());
    }

    private static void validateResult(OrderResult result) {
        double expected = result.subtotal() - result.discount() + result.shipping();
        if (Math.abs(expected - result.total()) > 0.01) {
            System.out.println("VALIDATION FAILED: expected " + expected + " but got " + result.total());
        } else {
            System.out.println("Validation passed");
        }
    }
}
