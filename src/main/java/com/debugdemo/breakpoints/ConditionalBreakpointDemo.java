package com.debugdemo.breakpoints;

import com.debugdemo.model.Order;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * DEMO: Conditional Breakpoints
 *
 * Run this, then set a conditional breakpoint on the line inside the loop
 * with condition: order.getTotal() > 10000
 *
 * Instead of stopping 1000 times, the debugger stops only on the orders
 * that actually matter.
 */
public class ConditionalBreakpointDemo {

    public static void main(String[] args) {
        List<Order> orders = generateOrders(1000);

        for (Order order : orders) {
            processOrder(order); // <-- Set conditional breakpoint here: order.getTotal() > 10000
        }

        System.out.println("Processed " + orders.size() + " orders");
    }

    private static void processOrder(Order order) {
        if (order.getTotal() > 10000) {
            System.out.println("HIGH VALUE: " + order);
        }
    }

    private static List<Order> generateOrders(int count) {
        Random rng = new Random(42);
        List<Order> orders = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            Order order = new Order("ORD-" + i, "Customer-" + i);
            int itemCount = rng.nextInt(5) + 1;
            for (int j = 0; j < itemCount; j++) {
                BigDecimal price = BigDecimal.valueOf(rng.nextInt(5000) + 1);
                order.addItem("Product-" + j, rng.nextInt(10) + 1, price);
            }
            orders.add(order);
        }
        return orders;
    }
}
