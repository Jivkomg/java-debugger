package com.debugdemo.advanced;

import com.debugdemo.model.Order;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * DEMO: Object Marking — Track Specific Instances Across Scopes
 *
 * Object Marking lets you assign a global debug-time label to a specific object
 * instance. You can then refer to it by name in conditional breakpoints, watches,
 * and evaluate expressions — even in scopes where the original variable is gone.
 *
 * Steps:
 * 1. Set a breakpoint in createOrders() after "specialOrder" is created
 * 2. In the Variables panel, right-click specialOrder → "Mark Object" → name it "tracked"
 * 3. Now "tracked" is a global label for that specific instance
 * 4. Set a conditional breakpoint in processOrder() with condition: order == tracked
 * 5. Resume — the debugger skips all orders EXCEPT the one you marked
 *
 * Why this is better than watching identity hash codes:
 * - No need to memorize "Object@4a574795" on pen and paper
 * - Works across method boundaries, threads, and collections
 * - Can use the marker in conditional breakpoints: order == myMarkedOrder
 * - Can use in Evaluate Expression: tracked.getTotal()
 *
 * In IntelliJ: Variables panel → right-click object → "Mark Object" → enter label
 */
public class ObjectMarkingDemo {

    public static void main(String[] args) {
        List<Order> orders = createOrders();

        System.out.println("Processing " + orders.size() + " orders...");
        for (Order order : orders) {
            processOrder(order);
        }

        transferBetweenContexts(orders);
    }

    private static List<Order> createOrders() {
        List<Order> orders = new ArrayList<>();

        orders.add(createOrder("ORD-A", "Alice", "Widget", 2, "19.99"));
        orders.add(createOrder("ORD-B", "Bob", "Gadget", 1, "149.99"));

        // BREAKPOINT HERE — Mark this object as "tracked"
        Order specialOrder = createOrder("ORD-C", "Carol", "Premium Item", 3, "299.99");
        orders.add(specialOrder);

        orders.add(createOrder("ORD-D", "Dave", "Basic Item", 5, "9.99"));
        orders.add(createOrder("ORD-E", "Eve", "Deluxe Item", 1, "499.99"));

        return orders;
    }

    // Set conditional breakpoint: order == tracked
    private static void processOrder(Order order) {
        double total = order.getTotal();
        String tier = total > 500 ? "PREMIUM" : total > 100 ? "STANDARD" : "BASIC";
        System.out.printf("  [%s] %s — %s — $%.2f%n",
                tier, order.getId(), order.getCustomerName(), total);
    }

    private static void transferBetweenContexts(List<Order> orders) {
        System.out.println("\nTransferring to fulfillment...");
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            // Even though the variable name is now 'o' instead of 'specialOrder',
            // the "tracked" marker still identifies it: o == tracked → true
            fulfill(o, i);
        }
    }

    private static void fulfill(Order order, int slot) {
        // The marker follows the object, not the variable name.
        // order == tracked is true here for the marked instance.
        System.out.printf("  Slot %d: fulfilling %s%n", slot, order.getId());
    }

    private static Order createOrder(String id, String customer, String product,
                                      int qty, String price) {
        Order order = new Order(id, customer);
        order.addItem(product, qty, new BigDecimal(price));
        return order;
    }
}
