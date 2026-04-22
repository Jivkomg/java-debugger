package com.debugdemo.advanced;

import java.util.*;

/**
 * DEMO: Memory Inspection — Show Objects of Type & Track New Instances
 *
 * IntelliJ's memory view lets you see every instance of a class in the JVM.
 * This is what Shai Almog calls "cheat mode."
 *
 * === Show Objects of Type ===
 * 1. Pause at a breakpoint
 * 2. Open the Memory tab in the debugger panel (or View → Tool Windows → Memory)
 * 3. Find the class you care about (e.g., "CacheEntry") — see instance count
 * 4. Double-click to see ALL instances of that class in the entire JVM
 * 5. You can filter, inspect, and evaluate expressions on any instance
 *
 * === Track New Instances ===
 * 1. In the Memory tab, enable "Track New Instances" for a class
 * 2. Resume execution, then pause again
 * 3. The diff shows EXACTLY which new objects were allocated between the two pauses
 * 4. Double-click a new instance to see its allocation stack trace
 * 5. This is how you find unexpected allocations and memory leaks
 *
 * This demo creates objects in phases so you can track allocations between breakpoints.
 */
public class MemoryInspectionDemo {

    static class CacheEntry {
        final String key;
        final Object value;
        final long timestamp;

        CacheEntry(String key, Object value) {
            this.key = key;
            this.value = value;
            this.timestamp = System.currentTimeMillis();
        }

        @Override
        public String toString() {
            return "CacheEntry{" + key + "=" + value + "}";
        }
    }

    static class Notification {
        final String recipient;
        final String message;
        final boolean read;

        Notification(String recipient, String message) {
            this.recipient = recipient;
            this.message = message;
            this.read = false;
        }
    }

    private static final Map<String, CacheEntry> cache = new HashMap<>();
    private static final List<Notification> notifications = new ArrayList<>();

    public static void main(String[] args) {
        // === PHASE 1 ===
        // BREAKPOINT HERE — check Memory tab.
        // CacheEntry count should be 0, Notification count should be 0.
        // Enable "Track New Instances" for both CacheEntry and Notification.
        System.out.println("Phase 1: Initial state");

        populateCache();

        // === PHASE 2 ===
        // BREAKPOINT HERE — Memory tab now shows:
        //   CacheEntry: 5 instances (all new since Phase 1)
        //   Notification: 0 instances (none yet)
        // Double-click CacheEntry to see all 5 instances.
        System.out.println("Phase 2: Cache populated (" + cache.size() + " entries)");

        sendNotifications();

        // === PHASE 3 ===
        // BREAKPOINT HERE — Memory tab shows:
        //   CacheEntry: still 5
        //   Notification: 8 instances (new since Phase 2)
        // The diff clearly shows what was allocated in each phase.
        System.out.println("Phase 3: Notifications sent (" + notifications.size() + ")");

        simulateLeak();

        // === PHASE 4 ===
        // BREAKPOINT HERE — Memory tab shows CacheEntry growing unexpectedly.
        // The diff between Phase 3 and Phase 4 reveals the leak.
        System.out.println("Phase 4: After processing (" + cache.size() + " cache entries — leak!)");
    }

    private static void populateCache() {
        cache.put("config.db.host", new CacheEntry("config.db.host", "localhost"));
        cache.put("config.db.port", new CacheEntry("config.db.port", 5432));
        cache.put("config.app.name", new CacheEntry("config.app.name", "DebugDemo"));
        cache.put("config.app.version", new CacheEntry("config.app.version", "1.0"));
        cache.put("config.cache.ttl", new CacheEntry("config.cache.ttl", 300));
    }

    private static void sendNotifications() {
        String[] users = {"alice", "bob", "carol", "dave"};
        for (String user : users) {
            notifications.add(new Notification(user, "Welcome to the platform!"));
            notifications.add(new Notification(user, "Your settings have been updated."));
        }
    }

    private static void simulateLeak() {
        for (int i = 0; i < 1000; i++) {
            cache.put("temp-key-" + i, new CacheEntry("temp-key-" + i, "leaked-value-" + i));
        }
    }
}
