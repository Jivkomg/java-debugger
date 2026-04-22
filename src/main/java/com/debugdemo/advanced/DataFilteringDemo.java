package com.debugdemo.advanced;

import java.util.*;

/**
 * DEMO: Data Filtering in the Debugger
 *
 * When inspecting large arrays or collections in the Variables panel, scrolling
 * through thousands of entries is impractical. IntelliJ lets you FILTER the view
 * using Java expressions.
 *
 * Steps:
 * 1. Set a breakpoint after the data is loaded
 * 2. In the Variables panel, expand the array/collection
 * 3. Right-click → "Filter..." (or use the filter icon)
 * 4. Enter a Java expression that returns boolean:
 *
 *    For pixels array:     this == 0xFF0000   (find all red pixels)
 *    For orders list:      getTotal() > 1000
 *    For users map:        getValue().age > 30
 *    For strings array:    this.contains("ERROR")
 *
 * The debugger shows only matching elements with their original indices.
 * This is a massive time-saver for production data inspection.
 */
public class DataFilteringDemo {

    record Employee(String name, String department, int age, double salary) {}

    public static void main(String[] args) {
        int[] pixels = generatePixelData(10_000);
        List<Employee> employees = generateEmployees(500);
        String[] logLines = generateLogLines(1000);
        Map<String, Integer> wordFrequency = buildWordFrequencyMap();

        // BREAKPOINT HERE — try these filters in Variables panel:
        //
        // On pixels:        this > 0xF00000         (bright red-ish pixels)
        // On employees:     department.equals("Engineering") && salary > 100000
        // On logLines:      this.contains("ERROR")
        // On wordFrequency: getValue() > 10         (frequent words only)
        //
        System.out.println("Data loaded:");
        System.out.println("  Pixels:     " + pixels.length);
        System.out.println("  Employees:  " + employees.size());
        System.out.println("  Log lines:  " + logLines.length);
        System.out.println("  Words:      " + wordFrequency.size());

        long errorCount = Arrays.stream(logLines).filter(l -> l.contains("ERROR")).count();
        long highEarners = employees.stream().filter(e -> e.salary > 100_000).count();
        System.out.println("  Errors:     " + errorCount);
        System.out.println("  High pay:   " + highEarners);
    }

    private static int[] generatePixelData(int size) {
        Random rng = new Random(42);
        int[] pixels = new int[size];
        for (int i = 0; i < size; i++) {
            pixels[i] = rng.nextInt(0xFFFFFF + 1);
        }
        // Plant some known values for filtering
        pixels[42] = 0xFF0000;    // Pure red
        pixels[100] = 0x00FF00;   // Pure green
        pixels[256] = 0x0000FF;   // Pure blue
        pixels[999] = 0xFF0000;   // Another red
        return pixels;
    }

    private static List<Employee> generateEmployees(int count) {
        String[] departments = {"Engineering", "Sales", "Marketing", "Support", "HR", "Finance"};
        String[] firstNames = {"Alice", "Bob", "Carol", "Dave", "Eve", "Frank", "Grace", "Hank"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller"};
        Random rng = new Random(42);

        List<Employee> employees = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String name = firstNames[rng.nextInt(firstNames.length)] + " "
                    + lastNames[rng.nextInt(lastNames.length)];
            String dept = departments[rng.nextInt(departments.length)];
            int age = 22 + rng.nextInt(40);
            double salary = 40_000 + rng.nextInt(120_000);
            employees.add(new Employee(name, dept, age, salary));
        }
        return employees;
    }

    private static String[] generateLogLines(int count) {
        String[] levels = {"INFO", "INFO", "INFO", "DEBUG", "DEBUG", "WARN", "ERROR"};
        String[] messages = {
                "Request processed successfully",
                "Cache miss for key",
                "Connection established",
                "Slow query detected: 2500ms",
                "NullPointerException in UserService",
                "Authentication failed for user",
                "Database connection pool exhausted",
                "Rate limit exceeded"
        };
        Random rng = new Random(42);

        String[] lines = new String[count];
        for (int i = 0; i < count; i++) {
            String level = levels[rng.nextInt(levels.length)];
            String msg = messages[rng.nextInt(messages.length)];
            lines[i] = "[%s] 2024-01-15T10:%02d:%02d — %s".formatted(level, i / 60, i % 60, msg);
        }
        return lines;
    }

    private static Map<String, Integer> buildWordFrequencyMap() {
        String text = """
                the art of debugging is a skill that separates good developers from great ones
                debugging requires patience and systematic thinking not just random changes
                the debugger is your most powerful tool yet most developers barely scratch the surface
                every bug has a root cause and every root cause can be found with the right approach
                the best debuggers are not the fastest typists but the clearest thinkers
                """;

        Map<String, Integer> freq = new TreeMap<>();
        for (String word : text.split("\\s+")) {
            freq.merge(word.toLowerCase(), 1, Integer::sum);
        }
        return freq;
    }
}
