package com.debugdemo.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.math.BigDecimal;

/**
 * Processes orders through a multi-step pipeline.
 * Useful for demonstrating step-through debugging, binary search debugging,
 * and the call-chain inspection techniques.
 */
public class OrderProcessor {

    private static final Logger log = LoggerFactory.getLogger(OrderProcessor.class);
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("50.00");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("5.99");
    private static final double DISCOUNT_THRESHOLD = 100.0;
    private static final double DISCOUNT_RATE = 0.10;

    public OrderResult process(Order order) {
        MDC.put("orderId", order.getId());
        try {
            log.info("Processing order for {}", order.getCustomerName());

            validate(order);
            double subtotal = calculateSubtotal(order);
            double discount = applyDiscount(subtotal);
            BigDecimal shipping = calculateShipping(order);
            double finalTotal = subtotal - discount + shipping.doubleValue();

            order.setStatus(Order.OrderStatus.PROCESSING);
            log.info("Order processed — subtotal={}, discount={}, shipping={}, total={}",
                    subtotal, discount, shipping, finalTotal);

            return new OrderResult(order.getId(), subtotal, discount, shipping.doubleValue(), finalTotal);
        } finally {
            MDC.remove("orderId");
        }
    }

    private void validate(Order order) {
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order has no items");
        }
        for (var item : order.getItems()) {
            if (item.quantity() <= 0) {
                throw new IllegalArgumentException("Invalid quantity for " + item.product());
            }
            if (item.unitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Negative price for " + item.product());
            }
        }
        order.setStatus(Order.OrderStatus.VALIDATED);
    }

    private double calculateSubtotal(Order order) {
        return order.getTotal();
    }

    private double applyDiscount(double subtotal) {
        if (subtotal > DISCOUNT_THRESHOLD) {
            return subtotal * DISCOUNT_RATE;
        }
        return 0;
    }

    private BigDecimal calculateShipping(Order order) {
        BigDecimal total = order.getTotalSafe();
        if (total.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }
        return SHIPPING_FEE;
    }

    public record OrderResult(String orderId, double subtotal, double discount,
                               double shipping, double total) {}
}
