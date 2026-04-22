package com.debugdemo.threading;

/**
 * DEMO: Deadlock Detection
 *
 * Classic ABBA deadlock: Thread-ALPHA locks A then B, Thread-BETA locks B then A.
 * The sleep(100) on lines 27/37 makes the deadlock reliable — both threads have time
 * to acquire their first lock before trying the second.
 *
 * === How to run ===
 *
 * From terminal:
 *   java -cp "target/classes;target/lib/*" com.debugdemo.threading.DeadlockDemo
 *
 * Expected output (then the program HANGS):
 *   Thread-ALPHA acquired lockA
 *   Thread-BETA acquired lockB
 *
 * === Approach 1: Detect with jstack (production technique) ===
 *
 * 1. Open a SECOND terminal while the program is hung
 * 2. Run: jps                    — find the PID for DeadlockDemo
 * 3. Run: jstack [pid]           — produces a full thread dump
 * 4. Look for the section:
 *      "Found one Java-level deadlock:"
 *      "Thread-BETA": waiting to lock monitor ... which is held by "Thread-ALPHA"
 *      "Thread-ALPHA": waiting to lock monitor ... which is held by "Thread-BETA"
 * 5. jstack explicitly names both threads and the full lock cycle — the smoking gun
 *
 * === Approach 2: Detect with IntelliJ debugger ===
 *
 * 1. Right-click main() → Debug (instead of running from terminal)
 * 2. Wait for the deadlock (console stops after the two "acquired" lines)
 * 3. Open the Threads tab in the debugger panel
 * 4. Both Thread-ALPHA and Thread-BETA show state MONITOR (blocked)
 * 5. Click Thread-ALPHA — stack shows it's stuck at "synchronized (lockB)"
 * 6. Click Thread-BETA  — stack shows it's stuck at "synchronized (lockA)"
 * 7. The monitor info shows: "waiting to acquire lock held by Thread-BETA/ALPHA"
 *
 * === The fix ===
 *
 * Always acquire locks in the SAME global order. If methodTwo locked A first,
 * then B (same order as methodOne), the deadlock is impossible.
 *
 * === Audience takeaway ===
 *
 * If your application hangs in production, "jstack [pid]" is the first command
 * to run. It takes milliseconds and explicitly reports deadlocks.
 */
public class DeadlockDemo {

    private final Object lockA = new Object();
    private final Object lockB = new Object();

    public void methodOne() {
        synchronized (lockA) {
            System.out.println(Thread.currentThread().getName() + " acquired lockA");
            sleep(100);
            synchronized (lockB) {
                System.out.println(Thread.currentThread().getName() + " acquired lockB");
                doWork();
            }
        }
    }

    public void methodTwo() {
        synchronized (lockB) {
            System.out.println(Thread.currentThread().getName() + " acquired lockB");
            sleep(100);
            synchronized (lockA) {
                System.out.println(Thread.currentThread().getName() + " acquired lockA");
                doWork();
            }
        }
    }

    private void doWork() {
        System.out.println(Thread.currentThread().getName() + " doing work");
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public static void main(String[] args) {
        DeadlockDemo demo = new DeadlockDemo();

        Thread t1 = new Thread(demo::methodOne, "Thread-ALPHA");
        Thread t2 = new Thread(demo::methodTwo, "Thread-BETA");

        t1.start();
        t2.start();

        System.out.println("Deadlock demo started. Use jstack to detect:");
        System.out.println("  jps");
        System.out.println("  jstack <pid>");
    }
}
