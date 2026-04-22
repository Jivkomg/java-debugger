package com.debugdemo.advanced;

import java.util.Map;

/**
 * DEMO: Force Return — Skip a Method and Return Fake Data
 *
 * While paused inside a method, you can force it to return a specific value
 * immediately, skipping all remaining code. This lets you simulate edge cases
 * from production without reproducing them naturally.
 *
 * Steps:
 * 1. Set a breakpoint at the first line of fetchUserData()
 * 2. When hit, right-click the stack frame → "Force Return" (or use the menu)
 * 3. Enter a return value, e.g.: Map.of("name", "FAKE_USER", "role", "admin")
 * 4. The caller receives your fake data — see how the rest of the code handles it
 *
 * Use cases:
 * - Simulate a DB returning null to test null-handling
 * - Simulate an external API returning an error response
 * - Test how your code handles unexpected data shapes
 * - Reproduce a production bug from a customer report without hitting the real service
 *
 * In IntelliJ: Run → Force Return (or right-click frame → Force Return)
 *
 * Vs. Drop Frame:
 * - Drop Frame re-executes the ENTIRE method from scratch
 * - Force Return SKIPS the rest and returns your value immediately
 * - Force Return is more surgical — you control exactly what comes back
 */
public class ForceReturnDemo {

    public static void main(String[] args) {
        System.out.println("=== Force Return Demo ===\n");

        Map<String, String> userData = fetchUserData("user-42");
        System.out.println("Got user data: " + userData);

        String greeting = buildGreeting(userData);
        System.out.println("Greeting: " + greeting);

        boolean authorized = checkAuthorization(userData);
        System.out.println("Authorized: " + authorized);
    }

    /**
     * Set breakpoint here. Then Force Return with:
     *   Map.of("name", "FAKE_USER", "role", "admin")
     * or return null to test null-handling in the caller.
     */
    static Map<String, String> fetchUserData(String userId) {
        simulateSlowDatabaseCall();
        return Map.of(
                "name", "Alice",
                "role", "viewer",
                "email", "alice@example.com"
        );
    }

    static String buildGreeting(Map<String, String> userData) {
        String name = userData.getOrDefault("name", "Guest");
        String role = userData.getOrDefault("role", "unknown");
        return "Hello, %s! Your role is: %s".formatted(name, role);
    }

    static boolean checkAuthorization(Map<String, String> userData) {
        return "admin".equals(userData.get("role"));
    }

    private static void simulateSlowDatabaseCall() {
        try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
