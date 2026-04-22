package com.debugdemo.breakpoints;

import com.debugdemo.model.Order;
import com.debugdemo.model.OrderProcessor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DEMO: Logging Breakpoints (Non-Suspending Breakpoints)
 *
 * Problem: you want to trace execution flow and variable values but
 * don't want to stop the program or add print statements to source code.
 *
 * Fix: set a breakpoint, uncheck "Suspend", enable "Evaluate and log".
 * Enter an expression like:
 *   "Processing: " + order.getId() + " total=" + order.getTotal()
 *
 * The debugger prints to the console without stopping execution and
 * without modifying a single line of source code. No redeploy needed.
 *
 * In IntelliJ: right-click breakpoint > uncheck Suspend >
 *              check "Evaluate and log" > enter expression
 */
public class LoggingBreakpointDemo {

    public static void main(String[] args) {
        OrderProcessor processor = new OrderProcessor();

        List<Order> orders = List.of(
                createOrder("ORD-1", "Alice", "Widget", 2, "29.99"),
                createOrder("ORD-2", "Bob", "Gadget", 1, "149.99"),
                createOrder("ORD-3", "Carol", "Thingamajig", 5, "9.99")
        );

        for (Order order : orders) {
            // Set a LOGGING breakpoint here:
            // Expression: ">>> " + order.getId() + " | customer=" + order.getCustomerName() + " | total=" + order.getTotal()
            OrderProcessor.OrderResult result = processor.process(order);
            System.out.println("Result: " + result);
        }
    }

    private static Order createOrder(String id, String customer, String product,
                                      int qty, String price) {
        Order order = new Order(id, customer);
        order.addItem(product, qty, new BigDecimal(price));
        return order;
    }
}
