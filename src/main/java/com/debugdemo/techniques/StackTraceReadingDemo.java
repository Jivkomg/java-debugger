package com.debugdemo.techniques;

import java.util.List;
import java.util.Map;

/**
 * DEMO: Reading Stack Traces Like a Pro
 *
 * Key lessons:
 * 1. The root cause is almost NEVER on line 1 of the stack trace
 * 2. Read BOTTOM-UP to find the call chain
 * 3. Find the FIRST frame that is YOUR code (not a library/JDK frame)
 * 4. "Caused by" is often more important than the top-level exception
 *
 * Run this, then walk through the stack trace with the audience.
 */
public class StackTraceReadingDemo {

    public static void main(String[] args) {
        System.out.println("=== Example 1: Deep NPE ===");
        try {
            processUserRequest("alice", List.of("item1", "item2"));
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("\n  ^^^ The root cause is in UserService.getUserEmail()");
            System.out.println("  ^^^ Look for the FIRST frame with 'com.debugdemo' — that's your code\n");
        }

        System.out.println("=== Example 2: Chained Exception ===");
        try {
            loadConfiguration("missing.properties");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("\n  ^^^ Read 'Caused by' — the real issue is the missing file");
            System.out.println("  ^^^ The top-level ConfigException is just wrapping it\n");
        }

        System.out.println("=== Example 3: Misleading exception message ===");
        try {
            parseAndValidate("not-a-number");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("\n  ^^^ NumberFormatException at the bottom, but the misleading");
            System.out.println("  ^^^ 'Validation failed' message at the top obscures the cause\n");
        }
    }

    // --- Example 1: Deep NPE chain ---
    private static void processUserRequest(String userId, List<String> items) {
        UserService service = new UserService();
        String email = service.getUserEmail(userId);
        sendConfirmation(email, items);
    }

    private static void sendConfirmation(String email, List<String> items) {
        String body = "Your order of " + items.size() + " items is confirmed.";
        deliverEmail(email, body);
    }

    private static void deliverEmail(String email, String body) {
        System.out.println("Sending to " + email.toLowerCase() + ": " + body); // NPE here
    }

    // --- Example 2: Chained exception ---
    private static void loadConfiguration(String file) {
        try {
            readFile(file);
        } catch (Exception e) {
            throw new ConfigException("Failed to load config: " + file, e);
        }
    }

    private static void readFile(String file) {
        throw new java.io.UncheckedIOException(
                new java.io.FileNotFoundException(file));
    }

    // --- Example 3: Misleading message ---
    private static void parseAndValidate(String input) {
        try {
            int value = Integer.parseInt(input);
            System.out.println("Parsed: " + value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Validation failed for input", e);
        }
    }

    private static class UserService {
        private final Map<String, String> emailLookup = Map.of(
                "bob", "bob@example.com"
        );

        String getUserEmail(String userId) {
            return emailLookup.get(userId); // returns null for "alice"
        }
    }

    private static class ConfigException extends RuntimeException {
        ConfigException(String msg, Throwable cause) { super(msg, cause); }
    }
}
