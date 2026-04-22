package com.debugdemo.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {

    private final String id;
    private final String customerName;
    private final List<LineItem> items;
    private OrderStatus status;

    public Order(String id, String customerName) {
        this.id = id;
        this.customerName = customerName;
        this.items = new ArrayList<>();
        this.status = OrderStatus.CREATED;
    }

    public void addItem(String product, int quantity, BigDecimal unitPrice) {
        items.add(new LineItem(product, quantity, unitPrice));
    }

    /**
     * Intentionally uses double arithmetic to create a subtle precision bug.
     * Compare with {@link #getTotalSafe()}.
     */
    public double getTotal() {
        double total = 0;
        for (LineItem item : items) {
            total += item.quantity() * item.unitPrice().doubleValue();
        }
        return total;
    }

    public BigDecimal getTotalSafe() {
        return items.stream()
                .map(li -> li.unitPrice().multiply(BigDecimal.valueOf(li.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getId() { return id; }
    public String getCustomerName() { return customerName; }
    public List<LineItem> getItems() { return Collections.unmodifiableList(items); }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    @Override
    public String toString() {
        return "Order{id='%s', customer='%s', items=%d, total=%.2f, status=%s}"
                .formatted(id, customerName, items.size(), getTotal(), status);
    }

    public record LineItem(String product, int quantity, BigDecimal unitPrice) {}

    public enum OrderStatus {
        CREATED, VALIDATED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    }
}
