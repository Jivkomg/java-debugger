package com.debugdemo.threading;

import java.util.concurrent.*;

/**
 * DEMO: Async Stack Traces — Glued Stack Traces in IntelliJ
 *
 * When debugging async code, the stack trace shows only the executor thread.
 * You lose the context of WHO submitted the task. IntelliJ can "glue" these
 * together, showing the originating thread at the bottom of the stack.
 *
 * === Built-in Support ===
 * IntelliJ automatically glues stack traces for standard java.util.concurrent
 * classes (ExecutorService, CompletableFuture, etc.). Just set a breakpoint
 * inside the async task and look at the stack trace — the caller is visible.
 *
 * === Custom Async Frameworks ===
 * For custom async dispatchers, use JetBrains annotations:
 *
 *   @Async.Schedule   — on the method that submits/schedules the task
 *   @Async.Execute    — on the method that executes the task
 *
 * The debugger uses a shared key (a variable value) to link the two.
 *
 * === Thread Grouping ===
 * In the Threads panel, you can group threads by hierarchy.
 * This demo uses named thread groups to make this visible.
 */
public class AsyncStackTraceDemo {

    private static final ExecutorService ioPool = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "IO-Worker");
        t.setDaemon(true);
        return t;
    });

    private static final ExecutorService computePool = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "Compute-Worker");
        t.setDaemon(true);
        return t;
    });

    public static void main(String[] args) throws Exception {
        System.out.println("=== Async Stack Trace Demo ===");
        System.out.println("Set breakpoints inside the async tasks.");
        System.out.println("Check the stack trace — IntelliJ glues the caller context.\n");

        // Example 1: Simple executor — glued stack trace
        handleUserRequest("alice");

        // Example 2: CompletableFuture chain — async pipeline
        CompletableFuture<String> result = loadUserAsync("bob")
                .thenApplyAsync(AsyncStackTraceDemo::enrichUserData, computePool)
                .thenApplyAsync(AsyncStackTraceDemo::formatResponse, computePool);

        System.out.println("Pipeline result: " + result.get(5, TimeUnit.SECONDS));

        // Example 3: Nested async calls
        processOrderAsync("ORD-999").get(5, TimeUnit.SECONDS);

        ioPool.shutdown();
        computePool.shutdown();
        System.out.println("\nDone — check the glued stack traces in the debugger");
    }

    private static void handleUserRequest(String userId) throws Exception {
        System.out.println("[Main] Handling request for " + userId);

        // The task runs on ioPool, but IntelliJ shows this method in the stack trace
        Future<?> task = ioPool.submit(() -> {
            // BREAKPOINT HERE — check the stack trace.
            // You should see handleUserRequest() "below the fold" even though
            // this lambda runs on a different thread.
            System.out.println("[IO-Worker] Fetching data for " + userId);
            simulateWork(200);
            System.out.println("[IO-Worker] Done fetching " + userId);
        });

        task.get(5, TimeUnit.SECONDS);
    }

    private static CompletableFuture<String> loadUserAsync(String userId) {
        return CompletableFuture.supplyAsync(() -> {
            // BREAKPOINT HERE — the CompletableFuture chain is glued in the stack
            System.out.println("[IO] Loading user: " + userId);
            simulateWork(100);
            return "User{id=" + userId + ", name=Bob}";
        }, ioPool);
    }

    private static String enrichUserData(String userData) {
        // BREAKPOINT HERE — the stack shows the entire chain:
        // enrichUserData ← thenApplyAsync ← [glued] ← loadUserAsync ← main
        System.out.println("[Compute] Enriching: " + userData);
        simulateWork(50);
        return userData + " [enriched with preferences]";
    }

    private static String formatResponse(String enrichedData) {
        System.out.println("[Compute] Formatting: " + enrichedData);
        return "{\"response\": \"" + enrichedData + "\"}";
    }

    private static CompletableFuture<Void> processOrderAsync(String orderId) {
        return CompletableFuture.runAsync(() -> {
            System.out.println("[IO] Validating order " + orderId);
            simulateWork(100);
        }, ioPool).thenRunAsync(() -> {
            System.out.println("[Compute] Processing order " + orderId);
            simulateWork(150);
        }, computePool).thenRunAsync(() -> {
            // BREAKPOINT HERE — nested async, full chain visible
            System.out.println("[IO] Persisting order " + orderId);
            simulateWork(100);
        }, ioPool);
    }

    private static void simulateWork(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
