package com.debugdemo.traps;

/**
 * DEMO: Silent Integer Overflow
 *
 * Java does NOT throw an exception on integer overflow. The result wraps
 * around silently, producing a wrong (and often negative) value.
 *
 * This has caused real production bugs: calculating storage sizes, financial
 * amounts, timestamps, or array indices with large ints.
 */
public class SilentOverflowDemo {

    public static void main(String[] args) {
        System.out.println("=== Silent Overflow ===");

        int a = 1_000_000;
        int b = 1_000_000;
        int product = a * b;  // Overflows! No exception.
        System.out.println(a + " * " + b + " = " + product);
        System.out.println("Expected: 1,000,000,000,000");
        System.out.println("Actual:   " + product + " (WRONG — overflowed silently)");

        System.out.println();

        int seconds = Integer.MAX_VALUE;
        int millis = seconds * 1000;  // Overflow
        System.out.println("MAX_VALUE seconds in millis: " + millis + " (negative! overflow)");

        System.out.println("\n=== Fixes ===");

        long safeProd = (long) a * b;
        System.out.println("Fix 1 — cast to long: " + safeProd);

        try {
            int checked = Math.multiplyExact(a, b);
            System.out.println("Fix 2 — Math.multiplyExact: " + checked);
        } catch (ArithmeticException e) {
            System.out.println("Fix 2 — Math.multiplyExact threw: " + e.getMessage());
        }

        System.out.println("\n=== Real-World Example: File Size Calculation ===");
        int fileSizeMB = 2500;
        int bytesPerMB = 1024 * 1024;
        int totalBytesWrong = fileSizeMB * bytesPerMB;   // Overflows
        long totalBytesRight = (long) fileSizeMB * bytesPerMB;
        System.out.println("Wrong (int):  " + totalBytesWrong + " bytes");
        System.out.println("Right (long): " + totalBytesRight + " bytes");
    }
}
