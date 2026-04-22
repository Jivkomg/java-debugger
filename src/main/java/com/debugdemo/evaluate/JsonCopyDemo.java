package com.debugdemo.evaluate;

import com.debugdemo.model.Order;
import com.debugdemo.model.Order.OrderStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * DEMO: Copy Object as JSON from the Debugger
 *
 * The killer trick: while paused at a breakpoint, open Evaluate Expression (Alt+F8)
 * and run this one-liner to get a pretty-printed JSON copy of ANY object:
 *
 *   new com.fasterxml.jackson.databind.ObjectMapper()
 *       .setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
 *       .writerWithDefaultPrettyPrinter()
 *       .writeValueAsString(order)
 *
 * This works on any object in scope — no need to override toString(), no need to
 * write custom serializers. Just paste the expression, swap in your variable name,
 * and copy the result.
 *
 * Why this matters:
 * - Complex nested objects are unreadable in the Variables panel
 * - You can paste the JSON into a REST client, a test fixture, or a bug report
 * - Great for comparing "expected" vs "actual" state — paste both into a diff tool
 * - Works with collections, maps, nested objects, records — anything Jackson can serialize
 *
 * Pro tip: save this as a "Watch" expression so it updates live as you step through.
 * Pro tip: in IntelliJ, right-click a result → "Copy Value" to get it on your clipboard.
 */
public class JsonCopyDemo {

    public static void main(String[] args) {
        List<Order> orders = buildComplexOrderGraph();

        // BREAKPOINT HERE — then use Evaluate Expression with the ObjectMapper one-liner
        // Try each of these:
        //
        // 1. Single order as JSON:
        //    new com.fasterxml.jackson.databind.ObjectMapper()
        //        .setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        //        .writerWithDefaultPrettyPrinter()
        //        .writeValueAsString(orders.get(0))
        //
        // 2. Entire list as JSON:
        //    new com.fasterxml.jackson.databind.ObjectMapper()
        //        .setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        //        .writerWithDefaultPrettyPrinter()
        //        .writeValueAsString(orders)
        //
        // 3. Filtered subset:
        //    new com.fasterxml.jackson.databind.ObjectMapper()
        //        .writerWithDefaultPrettyPrinter()
        //        .writeValueAsString(orders.stream().filter(o -> o.getTotal() > 100).toList())
        //
        System.out.println("Orders loaded: " + orders.size());

        processAll(orders);
    }

    private static List<Order> buildComplexOrderGraph() {
        List<Order> orders = new ArrayList<>();

        Order o1 = new Order("ORD-1001", "Alice Johnson");
        o1.addItem("MacBook Pro 16\"", 1, new BigDecimal("2499.99"));
        o1.addItem("USB-C Hub", 2, new BigDecimal("49.99"));
        o1.addItem("Magic Mouse", 1, new BigDecimal("99.99"));
        o1.setStatus(OrderStatus.VALIDATED);
        orders.add(o1);

        Order o2 = new Order("ORD-1002", "Bob Smith");
        o2.addItem("Mechanical Keyboard", 1, new BigDecimal("159.99"));
        o2.addItem("Desk Mat", 1, new BigDecimal("29.99"));
        o2.setStatus(OrderStatus.PROCESSING);
        orders.add(o2);

        Order o3 = new Order("ORD-1003", "Carol Williams");
        o3.addItem("Monitor 4K", 2, new BigDecimal("549.99"));
        o3.addItem("Monitor Arm", 2, new BigDecimal("89.99"));
        o3.addItem("HDMI Cable", 4, new BigDecimal("12.99"));
        o3.setStatus(OrderStatus.SHIPPED);
        orders.add(o3);

        Order o4 = new Order("ORD-1004", "Dave Brown");
        o4.addItem("Standing Desk", 1, new BigDecimal("799.00"));
        o4.addItem("Anti-Fatigue Mat", 1, new BigDecimal("45.00"));
        orders.add(o4);

        return orders;
    }

    private static void processAll(List<Order> orders) {
        for (Order order : orders) {
            System.out.printf("  %s | %s | $%.2f | %s%n",
                    order.getId(), order.getCustomerName(),
                    order.getTotal(), order.getStatus());
        }
    }
}
