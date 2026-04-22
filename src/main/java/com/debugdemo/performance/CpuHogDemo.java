package com.debugdemo.performance;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * DEMO: CPU Profiling — Finding the Hot Path
 *
 * This program has a performance problem hidden in an innocent-looking method.
 * CPU profiling with VisualVM, JFR, or async-profiler reveals the bottleneck.
 *
 * Steps:
 * 1. Start this program
 * 2. Attach VisualVM or start JFR:
 *    jcmd <pid> JFR.start duration=30s filename=recording.jfr
 * 3. Look at the CPU flame graph — inefficientLookup() dominates
 * 4. The fix: use a HashSet instead of linear search in a List
 *
 * async-profiler (if installed):
 *   ./profiler.sh -d 10 -f flamegraph.html <pid>
 */
public class CpuHogDemo {

    private static final List<String> blocklist = new ArrayList<>();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    public static void main(String[] args) {
        for (int i = 0; i < 50_000; i++) {
            blocklist.add("blocked-user-" + i + "@spam.com");
        }

        List<String> incomingEmails = generateEmails(10_000);

        System.out.println("Processing " + incomingEmails.size() + " emails...");
        long start = System.nanoTime();

        int processed = 0;
        for (String email : incomingEmails) {
            if (isValid(email) && !isBlocked(email)) {
                processed++;
            }
        }

        long elapsed = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("Processed %d emails in %d ms%n", processed, elapsed);
        System.out.println("Profile this with JFR or async-profiler to find the bottleneck");
    }

    private static boolean isValid(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /** The hot path — O(n) lookup in an ArrayList for every single email */
    private static boolean isBlocked(String email) {
        return blocklist.contains(email); // O(n) linear scan — should be a HashSet
    }

    private static List<String> generateEmails(int count) {
        List<String> emails = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            emails.add("user-" + i + "@example.com");
        }
        return emails;
    }
}
