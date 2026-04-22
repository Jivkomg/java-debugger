package com.debugdemo.traps;

/**
 * DEMO: String.equals() vs ==
 *
 * String interning makes == work sometimes, which makes the bug
 * intermittent and hard to catch. Strings from external sources
 * (user input, DB, HTTP, deserialization) are NOT interned.
 */
public class StringEqualsDemo {

    public static void main(String[] args) {
        // Compile-time constants are interned — == works "by accident"
        String s1 = "hello";
        String s2 = "hello";
        System.out.println("Literal == Literal:     " + (s1 == s2));       // true

        // Runtime-constructed strings are NOT interned
        String s3 = new String("hello");
        System.out.println("Literal == new String:  " + (s1 == s3));       // false

        // Concatenation at runtime creates a new object
        String s4 = "hel" + getLo();
        System.out.println("Literal == concat:      " + (s1 == s4));       // false

        // .equals() always works
        System.out.println("Literal .equals concat: " + s1.equals(s4));   // true

        System.out.println("\n=== Simulated External Input ===");
        String fromDb = simulateDbLookup("hello");
        String fromInput = simulateUserInput("hello");

        System.out.println("DB == Input:       " + (fromDb == fromInput));       // false
        System.out.println("DB .equals Input:  " + fromDb.equals(fromInput));   // true

        System.out.println("\n=== Defensive Pattern: null-safe comparison ===");
        String maybeNull = null;
        // maybeNull.equals("hello") would throw NPE
        System.out.println("\"hello\".equals(null): " + "hello".equals(maybeNull)); // false, no NPE
    }

    private static String getLo() {
        return "lo";
    }

    private static String simulateDbLookup(String value) {
        return new String(value);
    }

    private static String simulateUserInput(String value) {
        return new String(value.toCharArray());
    }
}
