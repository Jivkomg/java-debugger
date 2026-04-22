package com.debugdemo.techniques;

import java.util.ArrayList;
import java.util.List;

/**
 * DEMO: Minimal Reproducible Example
 *
 * "Strip everything until the bug still reproduces."
 *
 * This class starts with a complex system that has a bug buried in it.
 * The audience exercise: what is the SMALLEST code that reproduces the issue?
 *
 * The bug: prices with many decimal places cause floating-point comparison
 * to fail when checking totals. The minimal repro is just 3 lines.
 */
public class MinimalReproDemo {

    public static void main(String[] args) {
        System.out.println("=== Complex System (hard to see the bug) ===");
        complexSystemWithBug();

        System.out.println("\n=== Minimal Repro (bug is obvious) ===");
        minimalRepro();
    }

    private static void complexSystemWithBug() {
        List<Item> cart = new ArrayList<>();
        cart.add(new Item("Widget A", 3, 19.99));
        cart.add(new Item("Widget B", 2, 29.99));
        cart.add(new Item("Widget C", 1, 9.99));

        double calculatedTotal = 0;
        for (Item item : cart) {
            double lineTotal = item.qty * item.price;
            calculatedTotal += lineTotal;
            applyTax(lineTotal);
            logToAudit(item, lineTotal);
        }

        double expectedTotal = 3 * 19.99 + 2 * 29.99 + 1 * 9.99;

        if (calculatedTotal == expectedTotal) {
            System.out.println("Totals match: " + calculatedTotal);
        } else {
            System.out.println("MISMATCH! calculated=" + calculatedTotal
                    + " expected=" + expectedTotal
                    + " diff=" + (calculatedTotal - expectedTotal));
        }
    }

    /**
     * This is all you need to demonstrate the bug.
     * Everything else in the complex version is noise.
     */
    private static void minimalRepro() {
        double total = 0.1 + 0.2;
        System.out.println("0.1 + 0.2 == 0.3 ? " + (total == 0.3));
        System.out.println("0.1 + 0.2 = " + total);
        System.out.println("Fix: use BigDecimal or compare with epsilon");
        System.out.println("Math.abs(total - 0.3) < 1e-9 ? " + (Math.abs(total - 0.3) < 1e-9));
    }

    private static void applyTax(double amount) { /* side effect noise */ }
    private static void logToAudit(Item item, double total) { /* more noise */ }

    private record Item(String name, int qty, double price) {}
}
