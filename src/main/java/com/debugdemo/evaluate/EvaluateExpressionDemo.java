package com.debugdemo.evaluate;

import com.debugdemo.model.Order;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DEMO: Evaluate Expression (Alt+F8 in IntelliJ)
 *
 * Set a breakpoint on the "// PAUSE HERE" line and try these in Evaluate Expression:
 *
 * 1. Simple inspection:
 *    orders.size()
 *    orders.get(0).getTotal()
 *
 * 2. Complex expressions:
 *    orders.stream().mapToDouble(Order::getTotal).sum()
 *    orders.stream().filter(o -> o.getTotal() > 100).count()
 *
 * 3. Method calls on objects:
 *    orders.get(2).getCustomerName().toUpperCase()
 *
 * 4. MUTATE STATE (powerful but dangerous):
 *    orders.get(0).addItem("Bonus", 1, new BigDecimal("0.01"))
 *    -- after evaluating this, inspect orders.get(0).getTotal() again — it changed!
 *
 * 5. Test a fix live:
 *    orders.get(0).setStatus(Order.OrderStatus.CANCELLED)
 *    -- verify your fix logic works before writing it in code
 *
 * 6. Call static methods:
 *    String.format("Total orders: %d, Total value: %.2f", orders.size(),
 *        orders.stream().mapToDouble(Order::getTotal).sum())
 *
 * 7. COPY AS JSON (killer trick — see also JsonCopyDemo):
 *    new com.fasterxml.jackson.databind.ObjectMapper()
 *        .setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
 *        .writerWithDefaultPrettyPrinter()
 *        .writeValueAsString(orders.get(0))
 *    Then right-click the result → "Copy Value" to get the JSON on your clipboard.
 */
public class EvaluateExpressionDemo {

    public static void main(String[] args) {
        List<Order> orders = createSampleOrders();

        Map<String, Double> totalsByCustomer = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getCustomerName,
                        Collectors.summingDouble(Order::getTotal)));

        // PAUSE HERE — set a breakpoint on this line
        System.out.println("Totals by customer: " + totalsByCustomer);

        List<Order> highValue = orders.stream()
                .filter(o -> o.getTotal() > 100)
                .toList();

        System.out.println("High-value orders: " + highValue.size());
    }

    private static List<Order> createSampleOrders() {
        List<Order> orders = new ArrayList<>();

        Order o1 = new Order("ORD-1", "Alice");
        o1.addItem("Laptop", 1, new BigDecimal("999.99"));
        o1.addItem("Mouse", 2, new BigDecimal("29.99"));
        orders.add(o1);

        Order o2 = new Order("ORD-2", "Bob");
        o2.addItem("Keyboard", 1, new BigDecimal("79.99"));
        orders.add(o2);

        Order o3 = new Order("ORD-3", "Alice");
        o3.addItem("Monitor", 1, new BigDecimal("349.99"));
        orders.add(o3);

        Order o4 = new Order("ORD-4", "Carol");
        o4.addItem("USB Cable", 5, new BigDecimal("9.99"));
        orders.add(o4);

        return orders;
    }
}
