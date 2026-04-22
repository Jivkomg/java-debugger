package com.debugdemo.breakpoints;

import com.debugdemo.model.Order;

import java.math.BigDecimal;

/**
 * DEMO: Method Breakpoints
 *
 * Problem: Order.getTotal() is being called from multiple places and
 * returning unexpected values. You want to break on EVERY call to
 * getTotal() regardless of the caller.
 *
 * Fix: set a Method Breakpoint on Order.getTotal().
 * The debugger pauses every time the method is entered, and the call stack
 * shows you who called it.
 *
 * In IntelliJ: click the gutter on the method signature line (diamond icon).
 * You can choose to break on entry, exit, or both.
 *
 * Note: Method breakpoints are slower than line breakpoints because they
 * use a different JVMTI mechanism. Use them for diagnosis, then replace
 * with a line breakpoint once you've found the problematic caller.
 */
public class MethodBreakpointDemo {

    public static void main(String[] args) {
        Order order = new Order("ORD-1", "Alice");
        order.addItem("Widget", 3, new BigDecimal("19.99"));
        order.addItem("Gadget", 1, new BigDecimal("49.99"));

        printSummary(order);
        applyLoyaltyCheck(order);
        validateForShipping(order);
    }

    private static void printSummary(Order order) {
        System.out.println("Order total: " + order.getTotal());
    }

    private static void applyLoyaltyCheck(Order order) {
        if (order.getTotal() > 100) {
            System.out.println(order.getCustomerName() + " qualifies for loyalty points");
        }
    }

    private static void validateForShipping(Order order) {
        double total = order.getTotal();
        if (total < 25) {
            System.out.println("Minimum order for free shipping not met. Current: " + total);
        } else {
            System.out.println("Free shipping applied");
        }
    }
}
