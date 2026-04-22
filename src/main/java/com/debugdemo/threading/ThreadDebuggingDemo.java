package com.debugdemo.threading;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * DEMO: Multi-Threaded Debugging Techniques
 *
 * Three named threads (Reader/Processor/Writer) run concurrently at different
 * speeds (300ms/200ms/400ms). The program runs for 5 seconds then exits.
 * Tip: set a breakpoint on "demo.running = false" to prevent shutdown and give
 * yourself more time.
 *
 * === Demo 1: Thread-Specific Breakpoints ===
 *
 * 1. Set a breakpoint on the println inside reader() (line with "[Reader]")
 * 2. Right-click the breakpoint → change Suspend from "All" to "Thread"
 * 3. Run in debug mode
 * 4. Only Thread-Reader pauses — watch the console: [Processor] and [Writer]
 *    lines KEEP PRINTING while Reader is frozen
 * 5. Inspect the "batch" variable — it shows this thread's current iteration
 * 6. Resume (F9) → Reader continues, pauses again next iteration
 *
 * Key point: "Suspend: All" (the default) freezes every thread when any
 * breakpoint hits, hiding real timing behavior. "Suspend: Thread" is essential
 * for concurrency debugging.
 *
 * === Demo 2: Freeze / Resume Individual Threads ===
 *
 * 1. Set any breakpoint to pause execution
 * 2. Open the Threads tab in the debugger panel
 * 3. You see: Thread-Reader, Thread-Processor, Thread-Writer
 * 4. Right-click Thread-Writer → Freeze
 * 5. Resume all (F9) — Reader and Processor continue, Writer stays frozen
 * 6. Watch the console: [Writer] lines STOP while the others keep going
 * 7. Right-click Thread-Writer → Resume to unfreeze it
 *
 * This lets you isolate threads one by one, or simulate one component being
 * slow/stuck while others continue.
 *
 * === Demo 3: Inspecting Each Thread's Stack Independently ===
 *
 * 1. Set a breakpoint inside reader() with Suspend: All
 * 2. When paused, click between threads in the Threads tab:
 *    - Thread-Reader   → stack: reader() → lambda → pool internals
 *    - Thread-Processor → stack: processor() at a different point
 *    - Thread-Writer    → stack: writer() at yet another point
 * 3. Each thread's Variables panel shows its OWN locals:
 *    - Reader:    batch = N
 *    - Processor: item = M
 *    - Writer:    record = K
 *    Values differ because the threads run at different speeds.
 *
 * === Demo 4: Simulating a Timing Bug ===
 *
 * 1. Freeze Thread-Reader via the Threads tab (no breakpoint needed)
 * 2. Let Processor and Writer run for a few seconds — their counters advance
 * 3. Unfreeze Reader — it picks up exactly where it left off, completely
 *    unaware that the others are far ahead
 * 4. This simulates what happens in production when one thread gets a long
 *    GC pause or an I/O stall — the classic source of stale-data bugs
 *
 * === Audience takeaway ===
 *
 * - Always NAME your threads (setName). Without names, the Threads panel shows
 *   "pool-1-thread-1" — useless.
 * - "Suspend: Thread" vs "Suspend: All" is the single most important setting
 *   for concurrency debugging.
 * - The Threads tab is your radar: every thread, its state (RUNNING, SLEEPING,
 *   BLOCKED, WAITING), and you can freeze/resume individually.
 * - Production equivalent: jstack [pid] gives the same view as text output.
 */
public class ThreadDebuggingDemo {

    private volatile boolean running = true;

    public static void main(String[] args) throws InterruptedException {
        ThreadDebuggingDemo demo = new ThreadDebuggingDemo();
        ExecutorService pool = Executors.newFixedThreadPool(3, r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });

        pool.submit(() -> { Thread.currentThread().setName("Thread-Reader");    demo.reader(); });
        pool.submit(() -> { Thread.currentThread().setName("Thread-Processor"); demo.processor(); });
        pool.submit(() -> { Thread.currentThread().setName("Thread-Writer");    demo.writer(); });

        Thread.sleep(50000);
        demo.running = false;
        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);
        System.out.println("Demo complete");
    }

    private void reader() {
        int batch = 0;
        while (running) {
            System.out.println("[Reader]    Reading batch " + batch);
            simulateWork(3000);
            batch++;
        }
    }

    private void processor() {
        int item = 0;
        while (running) {
            System.out.println("[Processor] Processing item " + item);
            simulateWork(2000);
            item++;
        }
    }

    private void writer() {
        int record = 0;
        while (running) {
            System.out.println("[Writer]    Writing record " + record);
            simulateWork(4000);
            record++;
        }
    }

    private void simulateWork(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
