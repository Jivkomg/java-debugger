package com.debugdemo;

import com.debugdemo.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.math.BigDecimal;

/**
 * DEMO: Print Statements vs Structured Logging
 *
 * Side-by-side comparison. Shows why System.out.println is the wrong tool:
 * - No context (thread, timestamp, severity)
 * - No structured data for searching/filtering
 * - Can't turn off in production without removing code
 * - Breaks multithreaded output (interleaved lines)
 *
 * SLF4J + MDC gives you all of that for free.
 */
public class PrintVsLoggingDemo {

    private static final Logger log = LoggerFactory.getLogger(PrintVsLoggingDemo.class);

    public static void main(String[] args) {
        Order order = new Order("ORD-42", "Alice");
        order.addItem("Widget", 3, new BigDecimal("19.99"));

        System.out.println("=== The Print Statement Way (don't do this) ===");
        printDebugging(order);

        System.out.println("\n=== The Structured Logging Way ===");
        structuredLogging(order);
    }

    private static void printDebugging(Order order) {
        System.out.println("DEBUG: processing order " + order.getId());
        System.out.println("DEBUG: customer = " + order.getCustomerName());
        System.out.println("DEBUG: total = " + order.getTotal());
        System.out.println("DEBUG: items = " + order.getItems());
        // No timestamp, no thread, no severity, no MDC context
        // Have to remove all these lines before committing
    }

    private static void structuredLogging(Order order) {
        MDC.put("orderId", order.getId());
        MDC.put("customer", order.getCustomerName());
        try {
            log.info("Processing order — total={}, items={}",
                order.getTotal(), order.getItems().size());
            log.debug("Item details: {}", order.getItems());
            // debug() is suppressed in production via logback.xml — no code change needed
        } finally {
            MDC.clear();
        }
    }
}
