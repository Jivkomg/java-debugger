package com.debugdemo.advanced;

import com.debugdemo.model.Order;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * DEMO: Stream Debugger — Visual Stage-by-Stage Inspection
 *
 * IntelliJ's Stream Debugger shows a bird's-eye view of how objects flow
 * through each stage of a Stream pipeline: map, filter, flatMap, etc.
 *
 * Steps:
 * 1. Set a breakpoint on the stream pipeline line
 * 2. When paused, click "Trace Current Stream Chain" in the debugger toolbar
 *    (the button with the stream icon, or via menu)
 * 3. A visual panel opens showing each stage left-to-right
 * 4. You can see which elements survived each filter, how map transformed them, etc.
 *
 * This demo has intentionally complex pipelines to make the visual tool shine.
 * Without the stream debugger, understanding these pipelines requires mental execution.
 */
public class StreamDebuggerDemo {

    record Product(String name, String category, double price, int stock) {}
    record SalesRecord(String product, int quantity, double revenue) {}

    public static void main(String[] args) {
        List<Product> catalog = buildCatalog();
        List<SalesRecord> sales = buildSalesHistory();

        System.out.println("=== Pipeline 1: Product Analysis ===");
        analyzeProducts(catalog);

        System.out.println("\n=== Pipeline 2: Sales Aggregation ===");
        analyzeSales(sales);

        System.out.println("\n=== Pipeline 3: Cross-Reference ===");
        crossReference(catalog, sales);
    }

    /**
     * BREAKPOINT on the first stream line — trace this chain.
     * Stages: filter → map → sorted → distinct → collect
     */
    private static void analyzeProducts(List<Product> catalog) {
        List<String> premiumCategories = catalog.stream()
                .filter(p -> p.price > 50)
                .map(p -> p.category.toUpperCase())
                .sorted()
                .distinct()
                .collect(Collectors.toList());
        System.out.println("Premium categories: " + premiumCategories);

        Map<String, Double> avgPriceByCategory = catalog.stream()
                .collect(Collectors.groupingBy(
                        Product::category,
                        Collectors.averagingDouble(Product::price)));
        System.out.println("Avg price by category: " + avgPriceByCategory);

        Optional<Product> mostExpensive = catalog.stream()
                .max(Comparator.comparingDouble(Product::price));
        mostExpensive.ifPresent(p ->
                System.out.println("Most expensive: " + p.name + " ($" + p.price + ")"));
    }

    /**
     * BREAKPOINT here — the flatMap + groupingBy is a great stream debugger showcase.
     */
    private static void analyzeSales(List<SalesRecord> sales) {
        Map<String, Double> revenueByProduct = sales.stream()
                .collect(Collectors.groupingBy(
                        SalesRecord::product,
                        Collectors.summingDouble(SalesRecord::revenue)));
        System.out.println("Revenue by product: " + revenueByProduct);

        List<String> topSellers = sales.stream()
                .collect(Collectors.groupingBy(
                        SalesRecord::product,
                        Collectors.summingInt(SalesRecord::quantity)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        System.out.println("Top 3 sellers: " + topSellers);
    }

    private static void crossReference(List<Product> catalog, List<SalesRecord> sales) {
        Set<String> soldProducts = sales.stream()
                .map(SalesRecord::product)
                .collect(Collectors.toSet());

        List<Product> neverSold = catalog.stream()
                .filter(p -> !soldProducts.contains(p.name))
                .sorted(Comparator.comparingDouble(Product::price).reversed())
                .toList();

        System.out.println("Never sold (by price desc):");
        neverSold.forEach(p ->
                System.out.printf("  %s (%s) - $%.2f, stock: %d%n",
                        p.name, p.category, p.price, p.stock));
    }

    private static List<Product> buildCatalog() {
        return List.of(
                new Product("Laptop", "electronics", 999.99, 50),
                new Product("Mouse", "electronics", 29.99, 200),
                new Product("Keyboard", "electronics", 79.99, 150),
                new Product("Desk Lamp", "office", 45.00, 80),
                new Product("Standing Desk", "office", 599.00, 20),
                new Product("Notebook", "office", 5.99, 500),
                new Product("Coffee Mug", "kitchen", 12.99, 300),
                new Product("Blender", "kitchen", 89.99, 40),
                new Product("Headphones", "electronics", 199.99, 75),
                new Product("Webcam", "electronics", 69.99, 100),
                new Product("Monitor", "electronics", 449.99, 30),
                new Product("Pen Set", "office", 8.99, 250)
        );
    }

    private static List<SalesRecord> buildSalesHistory() {
        return List.of(
                new SalesRecord("Laptop", 5, 4999.95),
                new SalesRecord("Mouse", 50, 1499.50),
                new SalesRecord("Keyboard", 20, 1599.80),
                new SalesRecord("Laptop", 3, 2999.97),
                new SalesRecord("Headphones", 15, 2999.85),
                new SalesRecord("Mouse", 30, 899.70),
                new SalesRecord("Coffee Mug", 100, 1299.00),
                new SalesRecord("Blender", 8, 719.92),
                new SalesRecord("Keyboard", 10, 799.90),
                new SalesRecord("Headphones", 25, 4999.75)
        );
    }
}
